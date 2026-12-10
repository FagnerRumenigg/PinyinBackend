package org.fr.pinyin.dto;

import java.time.Instant;
import java.util.List;
import org.fr.pinyin.domain.DesiredEdition;
import org.fr.pinyin.domain.WishStatus;

/** @param copyId the copy that was acquired, only for a fulfilled wish */
public record WishResponse(
        Integer id,
        String title,
        List<String> authors,
        DesiredEdition desiredEdition,
        String link,
        String note,
        String fallbackCoverColor,
        WishStatus status,
        Instant createdAt,
        Integer copyId) {
}
