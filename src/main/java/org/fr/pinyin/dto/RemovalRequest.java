package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.LocalDate;
import org.fr.pinyin.domain.LoanOutcome;
import org.fr.pinyin.domain.RemovalReason;

/**
 * Data to take a copy out of the collection. Only the date is required.
 *
 * @param loanOutcome required when the copy is lent: whether it came back before leaving
 */
public record RemovalRequest(
        @NotNull(message = "A data da saída é obrigatória.")
        @PastOrPresent(message = "A data da saída não pode estar no futuro.") LocalDate removedOn,
        RemovalReason reason,
        String note,
        LoanOutcome loanOutcome) {

    public RemovalRequest {
        note = note == null || note.isBlank() ? null : note.strip();
    }
}
