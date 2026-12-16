package org.fr.pinyin.dto;

import java.util.List;

/**
 * @param position the number of the level, from 1
 * @param name     null while the user has not named it
 */
public record ShelfRowResponse(Integer id, int position, String name, List<ShelfCopyResponse> copies) {
}
