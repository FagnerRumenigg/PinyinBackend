package org.fr.pinyin.domain;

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

    static <T> T present(T value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
