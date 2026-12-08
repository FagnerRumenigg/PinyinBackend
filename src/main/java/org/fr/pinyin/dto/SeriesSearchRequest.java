package org.fr.pinyin.dto;

/**
 * Query parameters of the series listing.
 *
 * @param query part of the name; without it, every series is listed
 */
public record SeriesSearchRequest(String query) {

    public SeriesSearchRequest {
        query = query == null ? "" : query.strip();
    }
}
