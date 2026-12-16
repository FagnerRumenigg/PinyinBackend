package org.fr.pinyin.dto;

import java.util.List;

public record RegistryPageResponse<T>(
        List<T> items, int page, int size, long totalElements, int totalPages) {
}
