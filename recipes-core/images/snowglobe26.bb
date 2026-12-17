SUMMARY = "Linux draws into the web page: a snow globe as a device, and programs with windows"

require browser-image.inc

# The drivers are in the kernel of this machine only
COMPATIBLE_MACHINE = "^unkernel$"

IMAGE_INSTALL += "dom-calculator dom-status dom-hello dom-snowglobe os-release"

UNKERNEL_HTML_TITLE = "snowglobe26 - Mueller Embedded Linux"
UNKERNEL_HTML_MODULES = "domio-page snowglobe-page"
UNKERNEL_HTML_HINT = "dom-status"

# The login message (\n between lines)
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

ROOTFS_POSTPROCESS_COMMAND += "write_message"
write_message() {
    {
        printf '\nPrograms that open a window beside the terminal:\n\n'
        printf '  %b\n' "${DOM_MESSAGE}"
        printf '\nAdd & to keep the shell.\n'
        printf '\nThe snow globe is a device:\n\n'
        printf '  %b\n' "${DOM_MESSAGE_SNOWGLOBE}"
        printf '\n'
    } > ${IMAGE_ROOTFS}${sysconfdir}/motd
}
