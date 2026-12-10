package org.fr.pinyin.dto;

import java.util.List;

public record WishPageResponse(List<WishResponse> items, int page, int size, long totalElements, int totalPages) {
}
