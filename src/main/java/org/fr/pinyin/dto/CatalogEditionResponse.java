package org.fr.pinyin.dto;

import java.util.List;

/**
 * @param publisher null when not informed
 * @param cover     null when there is no cover
 */
public record CatalogEditionResponse(
        String isbn, String title, List<String> authors, String publisher, CatalogCoverResponse cover) {
}
