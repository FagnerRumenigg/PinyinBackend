package org.fr.pinyin.service;

import java.util.List;

/**
 * The typed text, ready for a query of copies.
 *
 * @param titlePattern  pattern that the title is compared with
 * @param isbn          the typed ISBN, or null when the text is not one
 * @param authorWorkIds works of the authors whose name has the text
 */
public record TextMatch(String titlePattern, String isbn, List<Integer> authorWorkIds) {
}
