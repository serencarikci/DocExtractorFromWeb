package com.docextractor.util;

public final class StringUtils {

    private StringUtils() {
    }

    public static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static String defaultIfEmpty(String value, String defaultValue) {
        return isNullOrEmpty(value) ? defaultValue : value;
    }
}
