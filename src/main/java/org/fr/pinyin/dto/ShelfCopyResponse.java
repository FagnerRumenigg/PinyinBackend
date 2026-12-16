package org.fr.pinyin.dto;

import java.util.List;
import org.fr.pinyin.domain.WorkType;

/**
 * A copy standing on a shelf: its summary and whether it is with someone.
 *
 * @param startsPile whether a new pile of the level begins at this copy
 */
public record ShelfCopyResponse(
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
        boolean startsPile) {
}
