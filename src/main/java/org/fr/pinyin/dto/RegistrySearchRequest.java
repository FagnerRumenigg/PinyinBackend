package org.fr.pinyin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Query parameters of the listings of series, authors and people, all optional.
 *
 * @param query part of the name
 * @param page  starts at zero
 */
public record RegistrySearchRequest(
        String query,
        @Min(value = 0, message = "A página começa em zero.") Integer page,
        @Min(value = 1, message = "O tamanho mínimo é 1.")
        @Max(value = 100, message = "O tamanho máximo é 100.") Integer size) {

    private static final int FIRST_PAGE = 0;
    private static final int PAGE_SIZE = 24;

    public RegistrySearchRequest {
        query = query == null ? "" : query.strip();
        page = page == null ? FIRST_PAGE : page;
        size = size == null ? PAGE_SIZE : size;
    }
}
