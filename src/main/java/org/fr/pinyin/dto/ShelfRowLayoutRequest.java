package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * The copies of a level, in the order they must stand on it.
 *
 * @param pileStarts the copies that begin a pile; null leaves the piles as they are
 */
public record ShelfRowLayoutRequest(
        @NotNull(message = "Prateleira inválida.") Integer rowId,
        @NotNull(message = "Informe os exemplares da prateleira.")
        List<@NotNull(message = "Exemplar inválido.") Integer> copyIds,
        List<@NotNull(message = "Exemplar inválido.") Integer> pileStarts) {
}
