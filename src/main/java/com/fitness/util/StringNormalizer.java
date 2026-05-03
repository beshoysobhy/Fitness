package com.shmamsa.util;

public final class StringNormalizer {
    private StringNormalizer() {
    }

    public static String normalizeEmail(String value) {
        return value == null ? null : value.trim().toLowerCase();
    }

    public static String cleanUsername(String value) {
        return value == null ? null : value.trim();
    }
}
