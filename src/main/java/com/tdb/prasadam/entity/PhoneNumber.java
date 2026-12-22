package com.tdb.prasadam.entity;

/** Devotee phone numbers are 10-digit Indian mobile numbers; the one rule used for orders and for search. */
public final class PhoneNumber {

    public static final String PATTERN = "^[6-9]\\d{9}$";

    private PhoneNumber() {
    }

    public static boolean isValid(String phone) {
        return phone != null && phone.matches(PATTERN);
    }
}
