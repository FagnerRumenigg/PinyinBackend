package org.fr.pinyin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.fr.pinyin.domain.LoanOutcome;

/**
 * Query parameters of the closed loans, all optional.
 *
 * @param query  part of the title or of the name of the person
 * @param outcome only the loans closed this way
 * @param page   starts at zero
 */
public record LoanHistorySearchRequest(
        String query,
        LoanOutcome outcome,
        @Min(value = 0, message = "A página começa em zero.") Integer page,
        @Min(value = 1, message = "O tamanho mínimo é 1.")
        @Max(value = 100, message = "O tamanho máximo é 100.") Integer size) {

    private static final int FIRST_PAGE = 0;
    private static final int PAGE_SIZE = 10;

    public LoanHistorySearchRequest {
        query = query == null ? "" : query.strip();
        page = page == null ? FIRST_PAGE : page;
        size = size == null ? PAGE_SIZE : size;
    }
}
