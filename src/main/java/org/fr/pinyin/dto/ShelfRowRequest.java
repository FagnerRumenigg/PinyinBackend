package org.fr.pinyin.dto;

import jakarta.validation.constraints.Size;

/** @param name what the user calls the level; blank brings the number back */
public record ShelfRowRequest(
        @Size(max = 60, message = "O nome da prateleira deve ter no máximo {max} caracteres.") String name) {
}
