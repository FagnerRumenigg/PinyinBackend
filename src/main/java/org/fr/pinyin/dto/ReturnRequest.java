package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.LocalDate;

/** Data of the return of a lent copy. Only the date is required. */
public record ReturnRequest(
        @NotNull(message = "A data da devolução é obrigatória.")
        @PastOrPresent(message = "A data da devolução não pode estar no futuro.") LocalDate returnedOn,
        String note) {

    public ReturnRequest {
        note = note == null || note.isBlank() ? null : note.strip();
    }
}
