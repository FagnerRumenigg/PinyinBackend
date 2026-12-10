package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.fr.pinyin.domain.DesiredEdition;

/**
 * Data of a wish. Only the title is required. Blank optional texts are treated as not informed.
 *
 * @param desiredEdition null while the edition was not chosen
 */
public record WishRequest(
        @NotBlank(message = "O título é obrigatório.") String title,
        List<@NotBlank(message = "O nome do autor não pode ficar em branco.") String> authors,
        DesiredEdition desiredEdition,
        @Size(max = 2000, message = "O link é longo demais.")
        @Pattern(regexp = "https?://\\S+", message = "Informe um link que comece com http:// ou https://.")
        String link,
        String note) {

    public WishRequest {
        authors = authors == null ? List.of() : authors;
        link = blankToNull(link);
        note = blankToNull(note);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
