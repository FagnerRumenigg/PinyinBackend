package org.fr.pinyin.dto;

/**
 * A cover offered by the catalog. It is saved only if the copy is sent with it.
 *
 * @param data   the image, in Base64 in the JSON
 * @param source who provided the image, to be credited
 */
public record CatalogCoverResponse(String contentType, byte[] data, String source) {
}
