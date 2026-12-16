package org.fr.pinyin.dto;

import java.util.List;
import org.fr.pinyin.domain.WorkType;

/**
 * A series, described by its last volume registered.
 *
 * @param volumes every volume saved, the ones that left the collection too
 */
public record SeriesSummaryResponse(
        String name, String editionName, List<String> authors, WorkType type, String publisher,
        int volumes) {
}
