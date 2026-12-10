package org.fr.pinyin.domain;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * ISBN-10 or ISBN-13 without separators.
 */
public record Isbn(String value) {

    private static final Pattern SEPARATORS = Pattern.compile("[\\s-]");
    private static final Pattern VALID = Pattern.compile("\\d{9}[\\dX]|\\d{13}");

    public Isbn {
        value = normalize(value);
        if (!VALID.matcher(value).matches()) {
            throw new IllegalArgumentException("O ISBN deve ter 10 ou 13 dígitos.");
        }
    }

    public static boolean isValid(String value) {
        return VALID.matcher(normalize(value)).matches();
    }

    /** Publishers in Brazil have the numbers that start with 85 or 65, after the 978 of the ISBN-13. */
    public boolean isBrazilian() {
        String group = value.length() == 13 ? value.substring(3) : value;
        boolean isBook = value.length() == 10 || value.startsWith("978");
        return isBook && (group.startsWith("85") || group.startsWith("65"));
    }

    private static String normalize(String value) {
        return SEPARATORS.matcher(value).replaceAll("").toUpperCase(Locale.ROOT);
    }
}
