SUMMARY = "EVerest modules for Venus OS"
HOMEPAGE = "https://github.com/philipptrenz/venus-everest-modules"
LICENSE = "CLOSED"

SRC_URI = " \
    git://github.com/philipptrenz/venus-everest-modules.git;protocol=https;branch=main \
    git://github.com/EVerest/EVerest.git;protocol=https;nobranch=1;name=everest;subdir=EVerest \
"
SRCREV = "23d7dc414c050af5947821a1f213b37c20a7300e"
# 2026.10.1, as in the workspace Cargo.toml
SRCREV_everest = "6ec45dd0bf8aa104074d659aad5488dba393145d"
SRCREV_FORMAT = "default_everest"
S = "${WORKDIR}/git"

require ${BPN}-crates.inc

inherit cargo cargo-update-recipe-crates

DEPENDS = "everest-core boost"
RDEPENDS:${PN} = "everest-core"

CARGO_BUILD_FLAGS += "--features module"
# everest-core's release profile for its own Rust modules: a panic ends the process
export CARGO_PROFILE_RELEASE_OPT_LEVEL = "z"
export CARGO_PROFILE_RELEASE_LTO = "fat"
export CARGO_PROFILE_RELEASE_CODEGEN_UNITS = "1"
export CARGO_PROFILE_RELEASE_PANIC = "abort"
export EVEREST_CORE_ROOT = "${STAGING_DATADIR}/everest"
export EVEREST_RS_LINK_DEPENDENCIES = "${WORKDIR}/everestrs-link-dependencies.txt"

# everestrs from the EVerest checkout above, which bitbake fetches, not cargo
do_configure:append() {
    e=${WORKDIR}/EVerest/lib/everest/framework/everestrs
    cat >> ${CARGO_HOME}/config.toml <<END
[patch."https://github.com/EVerest/EVerest.git"]
everestrs = { path = "$e/everestrs" }
everestrs-build = { path = "$e/everestrs-build" }
END
    sed -i '/^source = "git+https:\/\/github.com\/EVerest\/EVerest.git/d' ${S}/Cargo.lock
}

# What everest-core's CMake writes for its own Rust modules
do_compile:prepend() {
    printf '%s\n' ${STAGING_LIBDIR}/libeverestrs_sys.a ${STAGING_LIBDIR}/libframework.so \
        ${STAGING_LIBDIR}/libeverest_log.a > ${EVEREST_RS_LINK_DEPENDENCIES}
}

MODULES = "${libexecdir}/everest/modules"

# Each crate with a manifest.yaml is a module
do_install() {
    for manifest in ${S}/*/manifest.yaml; do
        m=$(basename $(dirname $manifest))
        install -d ${D}${MODULES}/$m
        install -m 0755 ${B}/target/${CARGO_TARGET_SUBDIR}/$m ${D}${MODULES}/$m/
        install -m 0644 $manifest ${D}${MODULES}/$m/
    done
}

FILES:${PN} = "${MODULES}"
# Source paths of everest-core's build, from its static libraries
INSANE_SKIP:${PN} = "buildpaths"
