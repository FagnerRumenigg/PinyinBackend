package org.fr.pinyin.dto;

import java.time.LocalDate;
import org.fr.pinyin.domain.LoanOutcome;
import org.fr.pinyin.domain.LoanStatus;

/**
 * @param status   only while the loan is open
 * @param closedOn null while the loan is open, as the outcome and the note of the return
 */
public record LoanResponse(
        String recipient,
        LocalDate lentOn,
        LocalDate dueOn,
        String note,
        LoanStatus status,
        LocalDate closedOn,
        LoanOutcome outcome,
        String returnNote) {
}
