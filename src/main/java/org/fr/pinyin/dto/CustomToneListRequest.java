package org.fr.pinyin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Query parameters of the saved tones, all optional.
 *
 * @param page starts at zero
 */
public record CustomToneListRequest(
        @Min(value = 0, message = "A página começa em zero.") Integer page,
        @Min(value = 1, message = "O tamanho mínimo é 1.")
        @Max(value = 100, message = "O tamanho máximo é 100.") Integer size) {

    private static final int FIRST_PAGE = 0;
    private static final int PAGE_SIZE = 24;

    public CustomToneListRequest {
        page = page == null ? FIRST_PAGE : page;
        size = size == null ? PAGE_SIZE : size;
    }
}
