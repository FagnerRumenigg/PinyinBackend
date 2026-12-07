package org.fr.pinyin.domain;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/** Form of a text used to search and sort: no accents, lower case. */
public final class SearchText {

    private static final Pattern ACCENTS = Pattern.compile("\\p{M}");

    private SearchText() {
    }

    public static String normalize(String text) {
        if (text == null) {
            return null;
        }
        String decomposed = Normalizer.normalize(text.strip(), Normalizer.Form.NFD);
        return ACCENTS.matcher(decomposed).replaceAll("").toLowerCase(Locale.ROOT);
    }
}
