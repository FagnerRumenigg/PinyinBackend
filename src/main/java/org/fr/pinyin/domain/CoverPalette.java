package org.fr.pinyin.domain;

import java.util.List;

/** The colors a cover without a picture can have: all dark enough for light text to be read on them. */
public final class CoverPalette {

    /** The ones drawn while the user has not chosen any. */
    public static final List<String> ORIGINAL =
            List.of("#214E32", "#7A2E2E", "#1F4260", "#5A3A6E", "#6B4A1F", "#2F5D5A");

    public static final List<String> AVAILABLE = List.of(
            "#214E32", "#56611F", "#2F5D5A", "#125E73", "#1F4260", "#3A3F8F", "#2E2E6E", "#5A3A6E",
            "#6E1F5C", "#8C2F4D", "#7A2E2E", "#8A4B14", "#6B4A1F", "#5C4033", "#4A4A4A", "#1C1C1C");

    private CoverPalette() {
    }
}
