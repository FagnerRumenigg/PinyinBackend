package org.fr.pinyin.dto;

import java.util.List;

public record CopyPageResponse(
        List<CopySummaryResponse> items, int page, int size, long totalElements, int totalPages) {
}
