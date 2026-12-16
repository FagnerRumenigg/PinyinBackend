package org.fr.pinyin.domain;

import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

/** The volumes of a series, numbered from one up to the total. */
public record SeriesVolumes(int total) {

    /** Far above the longest series, so that a typing mistake does not fill the collection. */
    public static final int MAXIMUM = 200;

    public SeriesVolumes {
        if (total < 1 || total > MAXIMUM) {
            throw new IllegalArgumentException("Informe de 1 a " + MAXIMUM + " volumes.");
        }
    }

    public List<Integer> missingFrom(Set<Integer> owned) {
        return IntStream.rangeClosed(1, total).filter(volume -> !owned.contains(volume)).boxed().toList();
    }
}
