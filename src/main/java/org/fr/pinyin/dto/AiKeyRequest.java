package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiKeyRequest(
        @NotBlank(message = "Informe a chave.")
        @Size(max = 300, message = "A chave deve ter no máximo 300 caracteres.")
        String apiKey) {

    public AiKeyRequest {
        apiKey = apiKey == null ? "" : apiKey.strip();
    }
}
