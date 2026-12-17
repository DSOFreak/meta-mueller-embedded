# A program for /dev/dom from a git repository (see dom-sources.inc).
#
# The repository has the name of the recipe, and a Makefile whose `install`
# honours DESTDIR and prefix. A recipe needs only SUMMARY, LICENSE,
# LIC_FILES_CHKSUM and, for a script, its interpreter in RDEPENDS.
require recipes-dom/dom-sources.inc

DOM_APP_REPO ?= "${BPN}"

SRC_URI = "${DOM_GIT}/${DOM_APP_REPO}.git;${DOM_GIT_PARAMS};name=${DOM_APP_REPO};destsuffix=${DOM_APP_REPO}"
S = "${UNPACKDIR}/${DOM_APP_REPO}"

# make takes CC, CFLAGS and LDFLAGS from the environment, -e puts them before
# the Makefile's own
EXTRA_OEMAKE = "-e prefix=${prefix}"

# The sources are unpacked afresh for every revision
CLEANBROKEN = "1"

do_install() {
    oe_runmake install DESTDIR=${D}
}
