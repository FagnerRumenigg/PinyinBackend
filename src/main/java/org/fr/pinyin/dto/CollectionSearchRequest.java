package org.fr.pinyin.dto;

import org.fr.pinyin.domain.CollectionOrder;

/**
 * Query parameters of the collection listing, all optional.
 *
 * @param query part of the name
 */
public record CollectionSearchRequest(String query, CollectionOrder sort) {

    public CollectionSearchRequest {
        query = query == null ? "" : query.strip();
        sort = sort == null ? CollectionOrder.NAME : sort;
    }
}
