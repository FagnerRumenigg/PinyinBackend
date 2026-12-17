package org.fr.pinyin.domain;

/**
 * Optional information of an edition. Only the volume is never null.
 *
 * @param pages how many pages the volume has, null when not informed
 */
public record EditionDetails(
        String publisher, Isbn isbn, String series, String editionName, Volume volume, Integer pages) {

    public EditionDetails {
        volume = volume == null ? Volume.unknown() : volume;
    }

    public static EditionDetails empty() {
        return new EditionDetails(null, null, null, null, null, null);
    }
}
