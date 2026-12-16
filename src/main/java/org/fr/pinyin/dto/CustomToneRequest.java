package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** A tone to keep, written as #RRGGBB. */
public record CustomToneRequest(
        @NotNull(message = "Informe a cor no formato #RRGGBB.")
        @Pattern(regexp = "#[0-9A-Fa-f]{6}", message = "Informe a cor no formato #RRGGBB.") String color) {
}
