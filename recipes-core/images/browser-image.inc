# A small image that runs in the browser, as one HTML file (machine unkernel)
LICENSE = "MIT"

# Runs in a sandbox without a network: log in as root without a password.
# For experiments only, also on other machines.
IMAGE_FEATURES = "empty-root-password allow-empty-password allow-root-login serial-autologin-root"

inherit core-image

# serial-autologin-root works with the agetty of util-linux only
IMAGE_INSTALL = "packagegroup-core-boot util-linux-agetty hello-mueller"
IMAGE_LINGUAS = ""
NO_RECOMMENDATIONS = "1"

# Free space for the user, in KiB; it compresses to almost nothing
IMAGE_ROOTFS_EXTRA_SPACE = "32768"
