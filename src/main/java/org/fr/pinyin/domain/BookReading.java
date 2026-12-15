package org.fr.pinyin.domain;

import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * What was read from the photo of a book. It comes from a model, so nothing is trusted as it arrives:
 * texts are stripped and cut, and what does not look like an ISBN or a volume is dropped.
 *
 * @param title     null when it could not be read
 * @param publisher null when it could not be read
 * @param isbn      null when it could not be read or is not an ISBN
 * @param volume    null when it could not be read
 */
public record BookReading(String title, List<String> authors, String publisher, String isbn, Integer volume) {

    public static final int MAXIMUM_TEXT_LENGTH = 200;
    private static final int MAXIMUM_AUTHORS = 10;
    private static final int MAXIMUM_VOLUME = 9999;
    private static final Pattern DIGITS = Pattern.compile("\\d{1,4}");

    public BookReading {
        title = text(title);
        publisher = text(publisher);
        authors = authors == null ? List.of() : authors.stream()
                .map(BookReading::text)
                .filter(Objects::nonNull)
                .distinct()
                .limit(MAXIMUM_AUTHORS)
                .toList();
        isbn = isbn != null && Isbn.isValid(isbn) ? new Isbn(isbn).value() : null;
        volume = volume != null && volume >= 0 && volume <= MAXIMUM_VOLUME ? volume : null;
    }

    /** The volume as the model writes it: only a plain number counts. */
    public static Integer volumeOf(String written) {
        String digits = written == null ? "" : written.strip();
        return DIGITS.matcher(digits).matches() ? Integer.valueOf(digits) : null;
    }

    public boolean hasIsbn() {
        return isbn != null;
    }

    public boolean hasTitle() {
        return title != null;
    }

    public boolean isEmpty() {
        return title == null && publisher == null && isbn == null && authors.isEmpty();
    }

    private static String text(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String stripped = value.strip();
        return stripped.length() > MAXIMUM_TEXT_LENGTH ? stripped.substring(0, MAXIMUM_TEXT_LENGTH) : stripped;
    }
}
