# IO-DOM: Linux drivers and programs that draw into the web page.
#
# The sources are git repositories in a directory of the build machine, so all
# of this is off by default and the layer builds without them. kas/io-dom.yml
# switches it on.

# /dev/dom in the kernel and its windows in the page
IO_DOM ?= "0"
# The snow globe, also in both
IO_DOM_SNOWGLOBE ?= "0"

# The directory of the repositories. In the container of kas it is the mount of
#   kas-container --runtime-args "-v /path/to/repositories:/dom:ro"
DOM_APPS_DIR ?= "/dom"

# The revisions with a driver or a page side. Programs have theirs in their recipe.
SRCREV_linux-domio = "f2fc6ec37741fcc11c5ce007f7650dcbbc770cd1"
SRCREV_dom-snowglobe = "36099ccd55d2b784ba2e9e05d9f50e9bc8cf0fb4"

# The repositories that are switched on
IO_DOM_REPOS = "${@io_dom_repos(d)}"

def io_dom_repos(d):
    enabled = lambda name: bb.utils.to_boolean(d.getVar(name), False)
    if not enabled("IO_DOM"):
        return ""
    return "linux-domio" + (" dom-snowglobe" if enabled("IO_DOM_SNOWGLOBE") else "")

def io_dom_uri(d):
    uri = " git://${DOM_APPS_DIR}/%s;protocol=file;branch=main;name=%s;destsuffix=%s"
    return d.expand("".join(uri % (repo, repo, repo) for repo in d.getVar("IO_DOM_REPOS").split()))

SRC_URI:append = "${@io_dom_uri(d)}"
