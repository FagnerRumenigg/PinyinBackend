package org.fr.pinyin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * @param position where the copy goes, starting at zero; past the end means last
 */
public record CollectionPositionRequest(
        @NotNull(message = "Informe a posição.")
        @Min(value = 0, message = "A posição começa em zero.") Integer position) {
}
