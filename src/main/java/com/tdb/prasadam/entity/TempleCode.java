package com.tdb.prasadam.entity;

/** A temple is identified by a short upper-case code such as SBM; there is no separate temple table. */
public final class TempleCode {

    public static final String PATTERN = "^[A-Z]{2,10}$";

    private TempleCode() {
    }

    public static boolean isValid(String code) {
        return code != null && code.matches(PATTERN);
    }
}
