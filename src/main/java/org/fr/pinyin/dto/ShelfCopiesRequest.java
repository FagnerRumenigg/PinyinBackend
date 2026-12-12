package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/** The copies to put on a level of a shelf or to take off it. */
public record ShelfCopiesRequest(
        @NotEmpty(message = "Escolha ao menos um exemplar.")
        List<@NotNull(message = "Exemplar inválido.") Integer> copyIds) {
}
