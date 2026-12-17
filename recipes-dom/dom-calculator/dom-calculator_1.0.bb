SUMMARY = "A calculator in the web page that calculates in Linux"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=9080dc2dec4e82e1916938ff2af3bece"

require recipes-dom/dom-app.inc

SRCREV = "21a61f0d22ea26dfc50b7bbc411632ea49dfde8f"

# Lua only, nothing is compiled
inherit allarch
RDEPENDS:${PN} = "lua"
