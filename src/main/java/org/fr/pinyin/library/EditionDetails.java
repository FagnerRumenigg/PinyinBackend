package org.fr.pinyin.library;

/**
 * Optional information of an edition. Only the volume is never null.
 */
public record EditionDetails(
        String publisher, String language, String format, Isbn isbn, String series, Volume volume) {

    public EditionDetails {
        volume = volume == null ? Volume.unknown() : volume;
    }

    public static EditionDetails empty() {
        return new EditionDetails(null, null, null, null, null, null);
    }
}
