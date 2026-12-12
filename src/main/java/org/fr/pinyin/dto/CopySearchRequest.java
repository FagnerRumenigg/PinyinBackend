package org.fr.pinyin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.fr.pinyin.domain.CopyOrder;

/**
 * Query parameters of the listing, all optional.
 *
 * @param query                part of the title or a whole ISBN
 * @param page                 starts at zero
 * @param sort                 order of the list, by default the one of the shelf
 * @param collectionId         only the copies of this collection
 * @param excludedCollectionId only the copies that are not in this collection
 * @param lent                 true for only the lent copies, false for only the ones on the shelf
 * @param searchAuthors        the query may also be part of the name of an author
 * @param unplaced             true for only the copies that are on no shelf
 */
public record CopySearchRequest(
        String query,
        @Min(value = 0, message = "A página começa em zero.") Integer page,
        @Min(value = 1, message = "O tamanho mínimo é 1.")
        @Max(value = 100, message = "O tamanho máximo é 100.") Integer size,
        CopyOrder sort,
        Integer collectionId,
        Integer excludedCollectionId,
        Boolean lent,
        Boolean searchAuthors,
        Boolean unplaced) {

    private static final int FIRST_PAGE = 0;
    private static final int PAGE_SIZE = 24;

    public CopySearchRequest {
        query = query == null ? "" : query.strip();
        page = page == null ? FIRST_PAGE : page;
        size = size == null ? PAGE_SIZE : size;
        sort = sort == null ? CopyOrder.SHELF : sort;
        searchAuthors = searchAuthors != null && searchAuthors;
        unplaced = unplaced != null && unplaced;
    }
}
