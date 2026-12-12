package org.fr.pinyin.dto;

import java.util.List;

public record ShelfDetailResponse(Integer id, String name, List<ShelfRowResponse> rows) {
}
