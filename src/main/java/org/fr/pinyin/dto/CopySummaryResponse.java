package org.fr.pinyin.dto;

import java.util.List;
import org.fr.pinyin.domain.WorkType;

/** @param coverId null without a picture; it changes whenever the picture changes */
public record CopySummaryResponse(
        Integer id,
        String title,
        WorkType type,
        List<String> authors,
        String series,
        String editionName,
        Integer volume,
        String isbn,
        String fallbackCoverColor,
        String coverId) {
}
