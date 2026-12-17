package org.fr.pinyin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.fr.pinyin.domain.SeriesKey;
import org.fr.pinyin.domain.SeriesVolumes;
import org.fr.pinyin.domain.WorkType;

/**
 * What the volumes of a series share. What changes from one to another, as the ISBN or what was paid,
 * is informed later, on each copy.
 *
 * @param series      when blank, the title names the series
 * @param editionName when blank, it is the common edition
 * @param volumes     how many volumes the series has, registered from the first
 */
public record SeriesRegistrationRequest(
        @NotBlank(message = "O título é obrigatório.") String title,
        String series,
        String editionName,
        @NotNull(message = "Informe quantos volumes a série tem.")
        @Min(value = 1, message = "Informe ao menos um volume.")
        @Max(value = SeriesVolumes.MAXIMUM, message = "Cadastre no máximo {value} volumes de uma vez.")
        Integer volumes,
        WorkType type,
        List<@NotBlank(message = "O nome do autor não pode ficar em branco.") String> authors,
        String publisher,
        List<@NotNull(message = "Coleção inválida.") Integer> collectionIds) {

    public String seriesName() {
        return series == null || series.isBlank() ? title.strip() : series.strip();
    }

    public SeriesKey seriesKey() {
        return new SeriesKey(seriesName(), editionName);
    }

    /** The registration of one of the volumes. */
    public CopyRequest toCopy(int volume) {
        return new CopyRequest(title, type, authors, publisher, null, seriesName(), editionName, volume,
                null, null, collectionIds, null, null, null);
    }
}
