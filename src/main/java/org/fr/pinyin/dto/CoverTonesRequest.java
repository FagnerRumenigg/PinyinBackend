package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CoverTonesRequest(
        @NotEmpty(message = "Escolha ao menos um tom.")
        List<@NotNull(message = "Tom inválido.") String> selected) {
}
