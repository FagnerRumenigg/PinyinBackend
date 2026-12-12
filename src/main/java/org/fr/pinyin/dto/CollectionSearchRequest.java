package org.fr.pinyin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.fr.pinyin.domain.CollectionOrder;

/**
 * Query parameters of the collection listing, all optional.
 *
 * @param query part of the name
 * @param ids   only these collections, as to know the names of the chosen ones
 * @param page  starts at zero
 */
public record CollectionSearchRequest(
        String query,
        CollectionOrder sort,
        List<Integer> ids,
        @Min(value = 0, message = "A página começa em zero.") Integer page,
        @Min(value = 1, message = "O tamanho mínimo é 1.")
        @Max(value = 100, message = "O tamanho máximo é 100.") Integer size) {

    private static final int FIRST_PAGE = 0;
    private static final int PAGE_SIZE = 24;

    public CollectionSearchRequest {
        query = query == null ? "" : query.strip();
        sort = sort == null ? CollectionOrder.NAME : sort;
        ids = ids == null ? List.of() : ids;
        page = page == null ? FIRST_PAGE : page;
        size = size == null ? PAGE_SIZE : size;
    }
}
