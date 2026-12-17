SUMMARY = "Command line tool and init script of the snow globe"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE-MIT;md5=18b23d941ed7af7468f50ae555c14a25"

# The driver and the scene of the same revision, see io-dom.inc
require recipes-dom/dom-app.inc

SRCREV = "ae43d4714aec26489fcdc79567962e7528b1657f"

inherit allarch update-rc.d

EXTRA_OEMAKE += "sysconfdir=${sysconfdir}"

# Switches the globe on at boot
INITSCRIPT_NAME = "snowglobe"
INITSCRIPT_PARAMS = "defaults 80 20"
