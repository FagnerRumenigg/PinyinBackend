package org.fr.pinyin.dto;

import java.util.List;

public record LoanPageResponse(
        List<LoanedCopyResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}
