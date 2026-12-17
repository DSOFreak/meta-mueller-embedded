require mueller-embedded-wasm-image.bb

SUMMARY = "The browser image with programs that draw into the web page"

# The programs, and what the login message says about them (\n between lines)
DOM_PROGRAMS = "dom-calculator dom-status dom-hello"
DOM_PROGRAMS += "${@'dom-snowglobe' if bb.utils.to_boolean(d.getVar('IO_DOM_SNOWGLOBE')) else ''}"
DOM_MESSAGE = "\
calculator   calculates in Linux, in Lua\n\
  dom-status   CPU, memory, disk, processes; reboots, too\n\
  dom-hello    the smallest example, a shell script\
"
DOM_MESSAGE_SNOWGLOBE = "\
snowglobe demo             a tour of the snow globe\n\
  snowglobe mode scene       a village instead of the circuit board\n\
  snowglobe set wind 80      or write to /sys/class/snowglobe/globe0/\n\
  snowglobe                  all its values\
"

IMAGE_INSTALL += "${DOM_PROGRAMS} os-release"

ROOTFS_POSTPROCESS_COMMAND += "write_dom_message"
write_dom_message() {
    {
        printf '\nPrograms that open a window beside the terminal:\n\n'
        printf '  %b\n' "${DOM_MESSAGE}"
        printf '\nAdd & to keep the shell.\n'
        if ${@bb.utils.to_boolean(d.getVar('IO_DOM_SNOWGLOBE')) and 'true' or 'false'}; then
            printf '\nThe snow globe is a device:\n\n'
            printf '  %b\n' "${DOM_MESSAGE_SNOWGLOBE}"
        fi
        printf '\n'
    } > ${IMAGE_ROOTFS}${sysconfdir}/motd
}
