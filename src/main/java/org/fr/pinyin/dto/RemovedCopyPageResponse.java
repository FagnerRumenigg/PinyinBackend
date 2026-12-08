package org.fr.pinyin.dto;

import java.util.List;

public record RemovedCopyPageResponse(
        List<RemovedCopyResponse> items, int page, int size, long totalElements, int totalPages) {
}
