package org.fr.pinyin.dto;

import java.util.List;

/**
 * @param registered     how many copies were registered
 * @param skippedVolumes the volumes of the series that were already in the collection
 */
public record SeriesRegistrationResponse(int registered, List<Integer> skippedVolumes) {
}
