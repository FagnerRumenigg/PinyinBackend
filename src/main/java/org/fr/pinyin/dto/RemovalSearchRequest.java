package org.fr.pinyin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.fr.pinyin.domain.RemovalOrder;
import org.fr.pinyin.domain.RemovalReason;

/**
 * Query parameters of the copies that left, all optional.
 *
 * @param query  part of the title
 * @param reason only the departures for this reason
 * @param page   starts at zero
 * @param sort   by default, the last to leave first
 */
public record RemovalSearchRequest(
        String query,
        RemovalReason reason,
        @Min(value = 0, message = "A página começa em zero.") Integer page,
        @Min(value = 1, message = "O tamanho mínimo é 1.")
        @Max(value = 100, message = "O tamanho máximo é 100.") Integer size,
        RemovalOrder sort) {

    private static final int FIRST_PAGE = 0;
    private static final int PAGE_SIZE = 10;

    public RemovalSearchRequest {
        query = query == null ? "" : query.strip();
        page = page == null ? FIRST_PAGE : page;
        size = size == null ? PAGE_SIZE : size;
        sort = sort == null ? RemovalOrder.RECENT : sort;
    }
}
