# Same as meta-everest's sqlite3 bbappend (DBSTAT virtual table, used by the
# libocpp AUTH_CACHE for OCPP 2.0.1), but for the target only. Changing the
# native sqlite3 changes python3-native and thereby invalidates the sstate of
# nearly every recipe, including the toolchain.
CFLAGS:append:class-target = " -DSQLITE_ENABLE_DBSTAT_VTAB"
