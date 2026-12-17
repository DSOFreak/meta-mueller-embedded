SUMMARY = "Small image for the unkernel Wasm kernel in the browser"
LICENSE = "MIT"

# Runs in a sandbox without a network: log in as root without a password
IMAGE_FEATURES = "empty-root-password allow-empty-password allow-root-login serial-autologin-root"

inherit core-image

# serial-autologin-root works with the agetty of util-linux only
IMAGE_INSTALL = "packagegroup-core-boot util-linux-agetty hello-mueller"
IMAGE_LINGUAS = ""
NO_RECOMMENDATIONS = "1"

IMAGE_FSTYPES = "ext4"
# Free space for the user, in KiB; it compresses to almost nothing
IMAGE_ROOTFS_EXTRA_SPACE = "32768"

# There are no virtual terminals; init would complain about the getty of tty1
ROOTFS_POSTPROCESS_COMMAND += "remove_vt_getty"
remove_vt_getty() {
    sed -i '/getty.*tty1$/d' ${IMAGE_ROOTFS}${sysconfdir}/inittab
}
