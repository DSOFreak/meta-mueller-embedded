SUMMARY = "The smallest experiment: a shell and a C program"

require browser-image.inc

UNKERNEL_HTML_TITLE = "helloworld - Mueller Embedded Linux"

ROOTFS_POSTPROCESS_COMMAND += "write_message"
write_message() {
    printf '\nHello! Type hello-mueller to run the example program.\n\n' > ${IMAGE_ROOTFS}${sysconfdir}/motd
}
