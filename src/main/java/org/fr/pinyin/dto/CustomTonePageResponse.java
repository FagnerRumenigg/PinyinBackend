package org.fr.pinyin.dto;

import java.util.List;

public record CustomTonePageResponse(List<CustomToneResponse> items, int page, int size, long totalElements,
        int totalPages) {
}
