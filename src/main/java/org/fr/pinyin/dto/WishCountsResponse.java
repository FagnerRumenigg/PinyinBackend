package org.fr.pinyin.dto;

/** How many wishes there are in each situation, for the tabs of the screen. */
public record WishCountsResponse(long pending, long fulfilled, long abandoned) {
}
