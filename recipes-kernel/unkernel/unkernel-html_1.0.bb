SUMMARY = "A Yocto image on the unkernel Wasm kernel, as one HTML file"
DESCRIPTION = "Embeds the Wasm kernel, a root file system, the JavaScript runtime \
of unkernel and a terminal in a single HTML file that runs without a server."
LICENSE = "GPL-2.0-only & MIT"
LIC_FILES_CHKSUM = " \
    file://LICENSE;md5=59530bdf33659b29e73d4adb9f9f6552 \
    file://LICENSE-MIT;md5=7e49bcf097ab4ab35219c6cc3bbcac7a \
    file://${UNPACKDIR}/xterm/package/LICENSE;md5=a6f7d231a2745fd8aaa465e2dd7c7c04 \
    file://${UNPACKDIR}/addon-fit/package/LICENSE;md5=a3f4800475c9254c3fd6abcffbc62d61 \
"

require unkernel-source.inc

XTERM_VERSION = "6.0.0"
XTERM_FIT_VERSION = "0.11.0"
SRC_URI = " \
    ${UNKERNEL_URI} \
    https://registry.npmjs.org/@xterm/xterm/-/xterm-${XTERM_VERSION}.tgz;name=xterm;subdir=xterm \
    https://registry.npmjs.org/@xterm/addon-fit/-/addon-fit-${XTERM_FIT_VERSION}.tgz;name=fit;subdir=addon-fit \
    file://page.html \
    file://page.ts \
    file://splitter.ts \
    file://absent.ts \
    file://assemble.py \
"
SRC_URI[xterm.sha256sum] = "908e66e04af6c8dc6b00dd3b54de088e2e81e5ed866284fd6c2fb3c2d1c7a3f6"
SRC_URI[fit.sha256sum] = "26003b4517a132b64e4ff228fd88a5fda3fff5e606c76093f6dcff772e9ecec0"

# The page side of the drivers of the IO-DOM, if IO_DOM is set
require recipes-dom/io-dom.inc

S = "${UNKERNEL_DIR}"
B = "${WORKDIR}/build"

INHIBIT_DEFAULT_DEPS = "1"
DEPENDS = "esbuild-native"

inherit deploy nopackages

PACKAGE_ARCH = "${MACHINE_ARCH}"
EXCLUDE_FROM_WORLD = "1"

# The aarch64 image to embed (it must provide an ext4 file system) and the
# guest's memory in MiB
UNKERNEL_HTML_IMAGE ?= "mueller-embedded-wasm-image"
UNKERNEL_HTML_MEMORY ?= "256"
# The command that an empty IO-DOM suggests
UNKERNEL_HTML_HINT ?= "dom-hello"

do_configure[noexec] = "1"
do_install[noexec] = "1"

do_compile[cleandirs] = "${B}"
do_compile[depends] += " \
    linux-unkernel:do_deploy \
    ${UNKERNEL_HTML_IMAGE}:do_image_complete \
"
do_compile() {
    domio=${UNPACKDIR}/absent.ts
    snowglobe=${UNPACKDIR}/absent.ts
    for repo in ${IO_DOM_REPOS}; do
        case $repo in
        linux-domio) domio=${UNPACKDIR}/$repo/page/domio.ts ;;
        dom-snowglobe) snowglobe=${UNPACKDIR}/$repo/page/scene.ts ;;
        esac
    done

    esbuild ${UNPACKDIR}/page.ts --bundle --minify --format=iife --target=es2022 \
        --alias:unkernel=${S}/js \
        --alias:xterm=${UNPACKDIR}/xterm/package/lib/xterm.mjs \
        --alias:xterm-fit=${UNPACKDIR}/addon-fit/package/lib/addon-fit.mjs \
        --alias:domio=$domio \
        --alias:snowglobe=$snowglobe \
        --define:import.meta.url='"https://unkernel.invalid/"' \
        --define:GUEST_MEMORY_MIB=${UNKERNEL_HTML_MEMORY} \
        --legal-comments=none --outfile=${B}/page.js

    printf '%s' "${UNKERNEL_HTML_HINT}" > ${B}/hint
    python3 ${UNPACKDIR}/assemble.py ${UNPACKDIR}/page.html ${B}/${UNKERNEL_HTML_IMAGE}.html \
        XTERM_CSS=${UNPACKDIR}/xterm/package/css/xterm.css \
        SCRIPT=${B}/page.js \
        HINT=${B}/hint \
        KERNEL=${DEPLOY_DIR_IMAGE}/unkernel.wasm \
        DISK=${DEPLOY_DIR_IMAGE}/${UNKERNEL_HTML_IMAGE}-${MACHINE}.rootfs.ext4
}

do_deploy() {
    install -m 0644 ${B}/${UNKERNEL_HTML_IMAGE}.html ${DEPLOYDIR}/
}
addtask deploy after do_compile before do_build
