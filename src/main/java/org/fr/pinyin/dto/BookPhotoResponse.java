package org.fr.pinyin.dto;

import java.util.List;

/**
 * What was read from the photo of a book, to fill the registration. Nothing is saved.
 *
 * @param title     null when it could not be read
 * @param publisher null when it could not be read
 * @param isbn      null when it could not be read
 * @param volume    null when it could not be read
 * @param editions  the editions the catalog knows for what was read, possibly none
 */
public record BookPhotoResponse(
        String title, List<String> authors, String publisher, String isbn, Integer volume,
        List<CatalogEditionResponse> editions) {
}
