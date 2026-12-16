package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.fr.pinyin.domain.WorkType;

/**
 * How a series should be. Only what differs from its last volume is written on the volumes.
 *
 * @param merge confirms joining with another series that already has the new name
 */
public record SeriesUpdateRequest(
        @NotBlank(message = "Informe o nome da série.") String name,
        String editionName,
        List<@NotBlank(message = "O nome do autor não pode ficar em branco.") String> authors,
        WorkType type,
        String publisher,
        Boolean merge) {

    public SeriesUpdateRequest {
        name = name == null ? null : name.strip();
        editionName = editionName == null || editionName.isBlank() ? null : editionName.strip();
        authors = authors == null ? List.of() : authors;
        merge = merge != null && merge;
        publisher = publisher == null || publisher.isBlank() ? null : publisher.strip();
    }
}
