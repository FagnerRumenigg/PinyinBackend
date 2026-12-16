package org.fr.pinyin.repository;

import org.fr.pinyin.domain.SeriesKey;

/** The little of a copy that is needed to mark it. */
public record CopyMark(Integer copyId, Integer workId, String series, String editionName) {

    /** The series and its edition in one text, as it is shown and asked for; null outside a series. */
    public String seriesLabel() {
        return series == null ? null : new SeriesKey(series, editionName).label();
    }

}
