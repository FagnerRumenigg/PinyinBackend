package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.LocalDate;

/** Data to lend a copy. The expected date of return and the note are optional. */
public record LoanRequest(
        @NotBlank(message = "Informe para quem é o empréstimo.") String recipient,
        @NotNull(message = "A data do empréstimo é obrigatória.")
        @PastOrPresent(message = "A data do empréstimo não pode estar no futuro.") LocalDate lentOn,
        LocalDate dueOn,
        String note) {

    public LoanRequest {
        recipient = recipient == null ? null : recipient.strip();
        note = note == null || note.isBlank() ? null : note.strip();
    }
}
