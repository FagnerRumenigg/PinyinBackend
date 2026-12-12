package org.fr.pinyin.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/** How a shelf is arranged: each level with its copies, in order. */
public record ShelfLayoutRequest(
        @NotNull(message = "Informe as prateleiras.")
        List<@Valid @NotNull(message = "Prateleira inválida.") ShelfRowLayoutRequest> rows) {
}
