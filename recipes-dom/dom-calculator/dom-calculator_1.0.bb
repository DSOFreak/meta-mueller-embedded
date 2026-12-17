SUMMARY = "A calculator in the web page that calculates in Linux"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=9080dc2dec4e82e1916938ff2af3bece"

require recipes-dom/dom-app.inc

# Lua only, nothing is compiled
inherit allarch
RDEPENDS:${PN} = "lua"
