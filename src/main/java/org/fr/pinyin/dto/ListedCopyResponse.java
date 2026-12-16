package org.fr.pinyin.dto;

import java.util.List;
import org.fr.pinyin.domain.WorkType;

/** A copy in the listing of the library, with its situation. */
public record ListedCopyResponse(
        Integer id,
        String title,
        WorkType type,
        List<String> authors,
        String series,
        String editionName,
        Integer volume,
        String isbn,
        String fallbackCoverColor,
        String coverId,
        boolean lent,
        List<CollectionNameResponse> collections) {
}
