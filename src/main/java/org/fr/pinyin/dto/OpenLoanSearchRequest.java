package org.fr.pinyin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.fr.pinyin.domain.LoanStatus;

/**
 * Query parameters of the open loans, all optional.
 *
 * @param query  part of the title or of the name of the person
 * @param status only the loans in this situation
 * @param page   starts at zero
 */
public record OpenLoanSearchRequest(
        String query,
        LoanStatus status,
        @Min(value = 0, message = "A página começa em zero.") Integer page,
        @Min(value = 1, message = "O tamanho mínimo é 1.")
        @Max(value = 100, message = "O tamanho máximo é 100.") Integer size) {

    private static final int FIRST_PAGE = 0;
    private static final int PAGE_SIZE = 10;

    public OpenLoanSearchRequest {
        query = query == null ? "" : query.strip();
        page = page == null ? FIRST_PAGE : page;
        size = size == null ? PAGE_SIZE : size;
    }
}
