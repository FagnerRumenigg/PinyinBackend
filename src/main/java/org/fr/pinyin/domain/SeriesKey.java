package org.fr.pinyin.domain;

/**
 * What identifies a series: its name and the edition it was published in. The same name in another
 * edition is another series.
 *
 * @param editionName null for the common edition
 */
public record SeriesKey(String name, String editionName) {

    public SeriesKey {
        editionName = editionName == null || editionName.isBlank() ? null : editionName.strip();
    }

    /** The form used to compare two series, whatever their case and accents. */
    public SeriesKey normalized() {
        return new SeriesKey(SearchText.normalize(name), SearchText.normalize(editionName));
    }

    public boolean isSameAs(SeriesKey other) {
        return normalized().equals(other.normalized());
    }

    /** How the series is written where only one text fits. */
    public String label() {
        return editionName == null ? name : name + " (" + editionName + ")";
    }
}
