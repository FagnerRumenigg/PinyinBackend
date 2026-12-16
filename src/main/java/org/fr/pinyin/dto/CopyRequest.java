package org.fr.pinyin.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.fr.pinyin.domain.CopyCondition;
import org.fr.pinyin.domain.WorkType;
import org.fr.pinyin.dto.validation.ValidIsbn;

/**
 * Data of a copy, for registration and edition. Only the title is required. Blank optional texts are treated as not informed.
 *
 * @param volume        null when not informed, zero for a single volume, otherwise its number
 * @param collectionIds the collections the copy is in; when absent, they are not changed
 */
public record CopyRequest(
        @NotBlank(message = "O título é obrigatório.") String title,
        WorkType type,
        List<@NotBlank(message = "O nome do autor não pode ficar em branco.") String> authors,
        String publisher,
        String language,
        String format,
        @ValidIsbn String isbn,
        String series,
        @PositiveOrZero(message = "O volume não pode ser negativo.") Integer volume,
        @PastOrPresent(message = "A data de aquisição não pode estar no futuro.") LocalDate acquiredOn,
        String notes,
        List<@NotNull(message = "Coleção inválida.") Integer> collectionIds,
        CopyCondition condition,
        String location,
        @PositiveOrZero(message = "O preço não pode ser negativo.")
        @Digits(integer = 7, fraction = 2, message = "Informe o preço com até duas casas depois da vírgula.")
        BigDecimal price) {

    public CopyRequest {
        authors = authors == null ? List.of() : authors;
        publisher = blankToNull(publisher);
        language = blankToNull(language);
        format = blankToNull(format);
        isbn = blankToNull(isbn);
        series = blankToNull(series);
        notes = blankToNull(notes);
        location = blankToNull(location);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
