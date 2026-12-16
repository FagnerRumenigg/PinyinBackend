package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/** The copies to delete for good. */
public record CopyDeletionRequest(
        @NotEmpty(message = "Escolha ao menos um exemplar.")
        List<@NotNull(message = "Exemplar inválido.") Integer> copyIds) {
}
