package org.fr.pinyin.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.fr.pinyin.domain.CopyCondition;
import org.fr.pinyin.domain.SeriesVolumes;
import org.fr.pinyin.domain.WorkType;

/**
 * What the copies of a series share. The ISBN and the cover change with each volume, so they are not here.
 *
 * @param series  when blank, the title names the series
 * @param volumes how many volumes the series has, registered from the first
 */
public record SeriesRegistrationRequest(
        @NotBlank(message = "O título é obrigatório.") String title,
        String series,
        @NotNull(message = "Informe quantos volumes a série tem.")
        @Min(value = 1, message = "Informe ao menos um volume.")
        @Max(value = SeriesVolumes.MAXIMUM, message = "Cadastre no máximo {value} volumes de uma vez.")
        Integer volumes,
        WorkType type,
        List<@NotBlank(message = "O nome do autor não pode ficar em branco.") String> authors,
        String publisher,
        String language,
        String format,
        @PastOrPresent(message = "A data de aquisição não pode estar no futuro.") LocalDate acquiredOn,
        String notes,
        List<@NotNull(message = "Coleção inválida.") Integer> collectionIds,
        CopyCondition condition,
        String location,
        @PositiveOrZero(message = "O preço não pode ser negativo.")
        @Digits(integer = 7, fraction = 2, message = "Informe o preço com até duas casas depois da vírgula.")
        BigDecimal price) {

    public String seriesName() {
        return series == null || series.isBlank() ? title.strip() : series.strip();
    }

    /** The registration of one of the volumes. */
    public CopyRequest toCopy(int volume) {
        return new CopyRequest(title, type, authors, publisher, language, format, null, seriesName(), volume,
                acquiredOn, notes, collectionIds, condition, location, price);
    }
}
