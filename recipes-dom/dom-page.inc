# The page side of a driver as a module for the image type html of meta-unkernel:
# page/ of the repository, and ${BPN}.ts of this layer that connects it.
require recipes-dom/dom-sources.inc

SRC_URI = " \
    ${DOM_GIT}/${DOM_PAGE_REPO}.git;${DOM_GIT_PARAMS};name=${DOM_PAGE_REPO};destsuffix=${DOM_PAGE_REPO} \
    file://${BPN}.ts \
"
S = "${UNPACKDIR}/${DOM_PAGE_REPO}"

inherit native

do_configure[noexec] = "1"
do_compile[noexec] = "1"

do_install() {
    modules=${D}${datadir}/unkernel-html/modules
    install -d $modules/${DOM_PAGE_REPO}
    install -m 0644 ${S}/page/*.ts $modules/${DOM_PAGE_REPO}/
    install -m 0644 ${UNPACKDIR}/${BPN}.ts $modules/
}
