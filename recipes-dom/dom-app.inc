# A program for /dev/dom from a local git repository (see io-dom.inc).
#
# The repository has the name of the recipe, and a Makefile whose `install`
# honours DESTDIR and prefix. A recipe needs only SUMMARY, LICENSE,
# LIC_FILES_CHKSUM, SRCREV and, for a script, its interpreter in RDEPENDS.
DOM_APPS_DIR ?= "/dom"
DOM_APP_REPO ?= "${BPN}"

SRC_URI = "git://${DOM_APPS_DIR}/${DOM_APP_REPO};protocol=file;branch=main;destsuffix=${DOM_APP_REPO}"
S = "${UNPACKDIR}/${DOM_APP_REPO}"

# The repositories are not on every machine
EXCLUDE_FROM_WORLD = "1"

# make takes CC, CFLAGS and LDFLAGS from the environment, -e puts them before
# the Makefile's own
EXTRA_OEMAKE = "-e prefix=${prefix}"

# The sources are unpacked afresh for every revision
CLEANBROKEN = "1"

do_install() {
    oe_runmake install DESTDIR=${D}
}
