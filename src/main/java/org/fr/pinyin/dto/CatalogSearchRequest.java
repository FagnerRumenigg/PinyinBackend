package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CatalogSearchRequest(
        @NotBlank(message = "Informe o título.")
        @Size(max = 200, message = "O título deve ter no máximo 200 caracteres.")
        String title) {

    public CatalogSearchRequest {
        title = title == null ? "" : title.strip();
    }
}
