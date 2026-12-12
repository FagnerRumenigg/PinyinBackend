package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotBlank;

public record ShelfRequest(@NotBlank(message = "O nome da estante é obrigatório.") String name) {
}
