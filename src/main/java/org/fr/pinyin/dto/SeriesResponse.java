package org.fr.pinyin.dto;

import java.util.List;
import org.fr.pinyin.domain.WorkType;

/** A saved series and what its volumes usually share, to fill in the next one. */
public record SeriesResponse(
        String name,
        List<String> authors,
        WorkType type,
        String publisher,
        String language,
        String format) {
}
