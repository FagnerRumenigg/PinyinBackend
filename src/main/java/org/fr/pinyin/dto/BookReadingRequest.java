package org.fr.pinyin.dto;

import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * What a person read from the photo of a book, for instance with the chat of an AI, to look for its
 * edition. Everything is optional, but something must be there.
 */
public record BookReadingRequest(
        @Size(max = 200, message = "O título deve ter no máximo 200 caracteres.") String title,
        @Size(max = 10, message = "Informe no máximo 10 autores.")
        List<@Size(max = 200, message = "O nome do autor deve ter no máximo 200 caracteres.") String> authors,
        @Size(max = 200, message = "A editora deve ter no máximo 200 caracteres.") String publisher,
        @Size(max = 40, message = "O ISBN deve ter no máximo 40 caracteres.") String isbn,
        Integer volume) {
}
