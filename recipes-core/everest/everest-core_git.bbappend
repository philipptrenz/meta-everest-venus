# The C++ side of everestrs, for Rust modules built outside everest-core, such as
# venus-everest-modules
do_install:append() {
    install -m 0644 ${B}/lib/everest/framework/everestrs/libeverestrs_sys.a ${D}${libdir}/
}
