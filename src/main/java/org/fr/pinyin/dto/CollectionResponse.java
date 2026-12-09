package org.fr.pinyin.dto;

import java.util.List;

/**
 * @param copyCount only the copies that are in the library
 * @param preview   a few of them, the last registered first
 */
public record CollectionResponse(
        Integer id, String name, String description, int copyCount, List<CopySummaryResponse> preview) {
}
