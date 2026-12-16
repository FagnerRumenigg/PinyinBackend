package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * @param merge confirms joining with another one that already has the new name
 */
public record RenameRequest(@NotBlank(message = "Informe o nome.") String name, Boolean merge) {

    public RenameRequest {
        name = name == null ? null : name.strip();
        merge = merge != null && merge;
    }
}
