SUMMARY = "EVerest modules for Venus OS"
HOMEPAGE = "https://github.com/philipptrenz/venus-everest-modules"
LICENSE = "CLOSED"

SRC_URI = " \
    git://github.com/philipptrenz/venus-everest-modules.git;protocol=https;branch=main \
    git://github.com/EVerest/EVerest.git;protocol=https;nobranch=1;name=everest;subdir=EVerest \
    git://github.com/victronenergy/venus-rust-libs.git;protocol=https;nobranch=1;name=rustlibs;subdir=venus-rust-libs \
"
SRCREV = "7194201141b431975deb7b45cb70b627108be575"
# 2026.10.1, as in the workspace Cargo.toml
SRCREV_everest = "6ec45dd0bf8aa104074d659aad5488dba393145d"
# velib and s2-evse, as in the workspace Cargo.lock
SRCREV_rustlibs = "c398b594192787befc11c54ee0c668a2a33dbca2"
SRCREV_FORMAT = "default_everest_rustlibs"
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

# everestrs, velib and s2-evse from the checkouts above, which bitbake fetches, not cargo
do_configure:append() {
    e=${WORKDIR}/EVerest/lib/everest/framework/everestrs
    r=${WORKDIR}/venus-rust-libs
    cat >> ${CARGO_HOME}/config.toml <<END
[patch."https://github.com/EVerest/EVerest.git"]
everestrs = { path = "$e/everestrs" }
everestrs-build = { path = "$e/everestrs-build" }
[patch."https://github.com/victronenergy/venus-rust-libs.git"]
velib = { path = "$r/velib" }
s2-evse = { path = "$r/s2-evse" }
END
    sed -i -e '/^source = "git+https:\/\/github.com\/EVerest\/EVerest.git/d' \
        -e '/^source = "git+https:\/\/github.com\/victronenergy\/venus-rust-libs.git/d' ${S}/Cargo.lock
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
