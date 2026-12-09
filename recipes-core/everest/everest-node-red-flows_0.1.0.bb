SUMMARY = "EVerest Node-RED flows and their dashboard nodes"
DESCRIPTION = "Same content as meta-everest's everest-node-red-flows, but \
installed with Venus' npm-online-install class instead of the npmsw fetcher."
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/Apache-2.0;md5=89aea4e17d99a7cacdbeed46a0096b10"

SRC_URI = " \
    file://package.json;subdir=${BP} \
    file://npm-shrinkwrap.json;subdir=${BP} \
    file://flows.json \
"
S = "${UNPACKDIR}/${BP}"

inherit npm-online-install

RDEPENDS:${PN} = "node-red"

do_install:append() {
    install -d ${D}${datadir}/everest/node-red
    install -m 0644 ${UNPACKDIR}/flows.json ${D}${datadir}/everest/node-red/
}

FILES:${PN} += "${datadir}/everest/node-red"
