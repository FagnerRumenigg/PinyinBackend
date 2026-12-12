package org.fr.pinyin.dto;

import java.util.List;

/** @param position the number of the level, from 1 */
public record ShelfRowResponse(Integer id, int position, List<CopySummaryResponse> copies) {
}
