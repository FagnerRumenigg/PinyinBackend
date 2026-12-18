package org.fr.pinyin.domain;

import java.util.Locale;

/** Guards for the invariants of the domain objects. */
final class Require {

    private Require() {
    }

    static String text(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.strip();
    }

    /** A color written as #RRGGBB, returned in capitals. */
    static String color(String value, String message) {
        if (value == null || !value.matches("#[0-9A-Fa-f]{6}")) {
            throw new IllegalArgumentException(message);
        }
        return value.toUpperCase(Locale.ROOT);
    }

    static <T> T present(T value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
