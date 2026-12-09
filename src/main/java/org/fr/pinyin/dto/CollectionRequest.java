package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotBlank;

/** Only the name is required. A blank description is treated as not informed. */
public record CollectionRequest(
        @NotBlank(message = "O nome da coleção é obrigatório.") String name,
        String description) {

    public CollectionRequest {
        description = description == null || description.isBlank() ? null : description.strip();
    }
}
