package org.fr.pinyin.dto;

import java.util.List;

public record ShelfPageResponse(
        List<ShelfResponse> items, int page, int size, long totalElements, int totalPages) {
}
