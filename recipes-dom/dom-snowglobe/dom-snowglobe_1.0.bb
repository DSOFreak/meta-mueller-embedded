SUMMARY = "Command line tool and init script of the snow globe"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE-MIT;md5=18b23d941ed7af7468f50ae555c14a25"

# The driver and the scene of the same revision, see io-dom.inc
require recipes-dom/dom-app.inc

SRCREV = "d97177d7519854e782459832a868fb12918abad1"

inherit allarch update-rc.d

EXTRA_OEMAKE += "sysconfdir=${sysconfdir}"

# Switches the globe on at boot
INITSCRIPT_NAME = "snowglobe"
INITSCRIPT_PARAMS = "defaults 80 20"
