require mueller-embedded-wasm-image.bb

SUMMARY = "The browser image with programs that draw into the web page"

# The programs, and what the login message says about them (\n between lines)
DOM_PROGRAMS = "dom-hello"
DOM_MESSAGE = "dom-hello   says hello in a window"

IMAGE_INSTALL += "${DOM_PROGRAMS}"

ROOTFS_POSTPROCESS_COMMAND += "write_dom_message"
write_dom_message() {
    {
        printf '\nPrograms that open a window beside the terminal:\n\n'
        printf '  %b\n' "${DOM_MESSAGE}"
        printf '\nAdd & to keep the shell.\n\n'
    } > ${IMAGE_ROOTFS}${sysconfdir}/motd
}
