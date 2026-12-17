SUMMARY = "unkernel: the Linux kernel compiled to WebAssembly"
DESCRIPTION = "Linux with the wasm architecture port of unkernel and kwemu, an \
aarch64 CPU emulator linked into the kernel. It runs unmodified aarch64 user \
space in Node.js and in browsers."
LICENSE = "GPL-2.0-only & MIT"
LIC_FILES_CHKSUM = " \
    file://LICENSE;md5=59530bdf33659b29e73d4adb9f9f6552 \
    file://LICENSE-MIT;md5=7e49bcf097ab4ab35219c6cc3bbcac7a \
"
SECTION = "kernel"

require unkernel-source.inc

SRC_URI = " \
    ${KERNELORG_MIRROR}/linux/kernel/v7.x/linux-${PV}.tar.xz;name=linux \
    ${UNKERNEL_URI} \
"
SRC_URI[linux.sha256sum] = "92e118f37ec9971bb20f91144cc5907fac4af7899f60109681ce2462e0e22eec"

# The drivers of the IO-DOM, if IO_DOM is set
require recipes-dom/io-dom.inc

S = "${UNKERNEL_DIR}"
LINUX_SRC = "${UNPACKDIR}/linux-${PV}"

# Everything is built with native tools; no target compiler or libc is needed
INHIBIT_DEFAULT_DEPS = "1"
DEPENDS = "unkernel-llvm-native zig-bin-native binaryen-native bc-native bison-native flex-native"

inherit deploy nopackages

PACKAGE_ARCH = "${MACHINE_ARCH}"
EXCLUDE_FROM_WORLD = "1"

# The kernels to build: "up" (one CPU) and "smp" (one Wasm instance per CPU)
UNKERNEL_VARIANTS ?= "up smp"

B = "${WORKDIR}/build"
do_configure[cleandirs] = "${B}"

export ZIG_GLOBAL_CACHE_DIR = "${WORKDIR}/zig-cache"
export KBUILD_BUILD_USER = "unkernel"
export KBUILD_BUILD_HOST = "unkernel"
KBUILD_BUILD_VERSION = "${@d.getVar('SRCREV_unkernel')[:12]}"
export KBUILD_BUILD_VERSION

apply_unkernel_patches() {
    cd ${LINUX_SRC}
    while read -r p; do
        bbnote "Applying $p"
        patch -p1 --forward --fuzz=0 < ${S}/kernel/patches/linux/$p || bbfatal "$p does not apply"
    done < ${S}/kernel/patches/linux/series
}
do_patch[postfuncs] += "apply_unkernel_patches"

# unkernel_make VARIANT TARGET...
# Kbuild links host programs with lld when LLVM is set, unless told otherwise
unkernel_make() {
    variant=$1
    shift
    oe_runmake -C ${LINUX_SRC} O=${B}/$variant ARCH=wasm \
        LLVM=${S}/kernel/tools/fake-llvm/ \
        REAL_LLVM=${STAGING_LIBDIR_NATIVE}/unkernel-llvm/bin/ \
        CROSS_COMPILE=wasm64-unknown-unknown- \
        HOSTCC="${BUILD_CC} ${BUILD_CFLAGS}" \
        HOSTCXX="${BUILD_CXX} ${BUILD_CXXFLAGS}" \
        HOSTLDFLAGS="${BUILD_LDFLAGS} -fuse-ld=bfd" \
        KWEMU=${B}/kwemu-$variant/lib/libkwemu.a \
        "$@"
}

# There are no modules, so the drivers of IO_DOM_REPOS are built in. Each
# repository brings in driver/: sources, headers for include/linux, pieces of
# Kconfig and Makefile, and the options it needs in *.config.
IO_DOM_CONFIG = "${LINUX_SRC}/arch/wasm/configs/io_dom.config"

add_io_dom_drivers() {
    cd ${LINUX_SRC}
    rm -rf drivers/dom
    mkdir drivers/dom
    : > ${IO_DOM_CONFIG}
    for repo in ${IO_DOM_REPOS}; do
        from=${UNPACKDIR}/$repo/driver
        bbnote "Adding the drivers of $repo"
        cp $from/*.c drivers/dom/
        if ls $from/*.h > /dev/null 2>&1; then
            cp $from/*.h include/linux/
        fi
        cat $from/Kconfig* >> drivers/dom/Kconfig
        cat $from/Makefile* >> drivers/dom/Makefile
        cat $from/*.config >> ${IO_DOM_CONFIG}
    done
    if ! grep -q drivers/dom/ drivers/Kconfig; then
        sed -i 's,^endmenu$,source "drivers/dom/Kconfig"\n\nendmenu,' drivers/Kconfig
        echo 'obj-y += dom/' >> drivers/Makefile
    fi
}

# Kconfig drops an option silently if something it depends on is off
check_io_dom_config() {
    grep '^CONFIG_' ${IO_DOM_CONFIG} | while read -r option; do
        grep -qxF "$option" $1 || bbfatal "$option is not set in $1"
    done
}

do_configure() {
    unset CFLAGS CPPFLAGS CXXFLAGS LDFLAGS
    fragments=""
    if [ -n "${IO_DOM_REPOS}" ]; then
        add_io_dom_drivers
        fragments="$(basename ${IO_DOM_CONFIG})"
    fi
    for variant in ${UNKERNEL_VARIANTS}; do
        mkdir -p ${B}/$variant
        case $variant in
        up) unkernel_make $variant kw_defconfig $fragments ;;
        smp) unkernel_make $variant kw_defconfig kw_smp.config $fragments ;;
        *) bbfatal "Unknown variant '$variant' in UNKERNEL_VARIANTS" ;;
        esac
        if [ -n "$fragments" ]; then
            check_io_dom_config ${B}/$variant/.config
        fi
    done
}

do_compile() {
    unset CFLAGS CPPFLAGS CXXFLAGS LDFLAGS
    export KBUILD_BUILD_TIMESTAMP="$(LC_ALL=C date -u -d @${SOURCE_DATE_EPOCH})"

    for variant in ${UNKERNEL_VARIANTS}; do
        atomics=false
        if [ $variant = smp ]; then
            atomics=true
        fi
        cd ${S}
        zig build -Dkwemu-jit=true -Dkwemu-atomics=$atomics \
            --cache-dir ${WORKDIR}/zig-cache-$variant --prefix ${B}/kwemu-$variant

        unkernel_make $variant vmlinux

        # Lower the 64-bit memory to 32 bits: runs in every engine, also in
        # those without memory64
        wasm-opt ${B}/$variant/vmlinux -g --memory64-lowering --table64-lowering -O2 \
            -o ${B}/$variant/vmlinux32.wasm
    done
}

do_install[noexec] = "1"

do_deploy() {
    for variant in ${UNKERNEL_VARIANTS}; do
        suffix=""
        if [ $variant != up ]; then
            suffix="-$variant"
        fi
        install -m 0644 ${B}/$variant/vmlinux32.wasm ${DEPLOYDIR}/unkernel$suffix.wasm
        install -m 0644 ${B}/$variant/vmlinux ${DEPLOYDIR}/unkernel64$suffix.wasm
        install -m 0644 ${B}/$variant/.config ${DEPLOYDIR}/unkernel$suffix.config
    done
}
addtask deploy after do_compile before do_build
