package org.fr.pinyin.dto;

/**
 * @param rowCount how many levels it has
 * @param copyCount only the copies that are in the library
 */
public record ShelfResponse(Integer id, String name, int rowCount, int copyCount) {
}
