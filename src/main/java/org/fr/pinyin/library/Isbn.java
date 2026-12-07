package org.fr.pinyin.library;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * ISBN-10 or ISBN-13 without separators.
 */
public record Isbn(String value) {

    private static final Pattern SEPARATORS = Pattern.compile("[\\s-]");
    private static final Pattern VALID = Pattern.compile("\\d{9}[\\dX]|\\d{13}");

    public Isbn {
        value = SEPARATORS.matcher(value).replaceAll("").toUpperCase(Locale.ROOT);
        if (!VALID.matcher(value).matches()) {
            throw new IllegalArgumentException("O ISBN deve ter 10 ou 13 dígitos.");
        }
    }
}
