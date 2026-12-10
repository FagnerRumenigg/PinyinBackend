package org.fr.pinyin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.fr.pinyin.domain.WishOrder;
import org.fr.pinyin.domain.WishStatus;

/**
 * Query parameters of the wishes, all optional.
 *
 * @param query  part of the title
 * @param status by default, the pending ones
 * @param page   starts at zero
 * @param sort   by default, the last wished first
 */
public record WishSearchRequest(
        String query,
        WishStatus status,
        @Min(value = 0, message = "A página começa em zero.") Integer page,
        @Min(value = 1, message = "O tamanho mínimo é 1.")
        @Max(value = 100, message = "O tamanho máximo é 100.") Integer size,
        WishOrder sort) {

    private static final int FIRST_PAGE = 0;
    private static final int PAGE_SIZE = 10;

    public WishSearchRequest {
        query = query == null ? "" : query.strip();
        status = status == null ? WishStatus.PENDING : status;
        page = page == null ? FIRST_PAGE : page;
        size = size == null ? PAGE_SIZE : size;
        sort = sort == null ? WishOrder.NEWEST : sort;
    }
}
