# The drivers of the IO-DOM: /dev/dom and the snow globe
require recipes-dom/dom-sources.inc

SRC_URI:append:mueller-embedded = " \
    ${DOM_GIT}/linux-domio.git;${DOM_GIT_PARAMS};name=linux-domio;destsuffix=linux-domio \
    ${DOM_GIT}/dom-snowglobe.git;${DOM_GIT_PARAMS};name=dom-snowglobe;destsuffix=dom-snowglobe \
"
UNKERNEL_EXTRA_DRIVERS:append:mueller-embedded = " linux-domio/driver dom-snowglobe/driver"
