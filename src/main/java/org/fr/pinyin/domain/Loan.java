package org.fr.pinyin.domain;

import java.time.LocalDate;
import org.fr.pinyin.exception.DateOrderException;

/** A copy in someone else's hands. It stays open until it is closed with an outcome. */
public class Loan {

    private final Integer id;
    private final String recipient;
    private final LocalDate lentOn;
    private final LocalDate dueOn;
    private final String note;
    private LocalDate closedOn;
    private LoanOutcome outcome;
    private String returnNote;

    public Loan(String recipient, LocalDate lentOn, LocalDate dueOn, String note) {
        this(null, recipient, lentOn, dueOn, note, null, null, null);
        if (dueOn != null && dueOn.isBefore(lentOn)) {
            throw new DateOrderException("dueOn", "A previsão não pode ser anterior ao empréstimo.");
        }
    }

    public Loan(Integer id, String recipient, LocalDate lentOn, LocalDate dueOn, String note,
            LocalDate closedOn, LoanOutcome outcome, String returnNote) {
        this.id = id;
        this.recipient = Require.text(recipient, "O empréstimo precisa de um destinatário.");
        this.lentOn = Require.present(lentOn, "O empréstimo precisa de uma data.");
        this.dueOn = dueOn;
        this.note = note;
        this.closedOn = closedOn;
        this.outcome = outcome;
        this.returnNote = returnNote;
    }

    /**
     * @param dateField name of the date in the request, to point it out when it is before the loan
     */
    public void close(LoanOutcome how, LocalDate date, String observation, String dateField) {
        if (closedOn != null) {
            throw new IllegalStateException("Este empréstimo já foi encerrado.");
        }
        Require.present(date, "O encerramento precisa de uma data.");
        if (date.isBefore(lentOn)) {
            throw new DateOrderException(dateField, "A data não pode ser anterior ao empréstimo.");
        }
        outcome = Require.present(how, "O encerramento precisa de um desfecho.");
        closedOn = date;
        returnNote = observation;
    }

    /** Only open loans have a situation. It is late from the day after the expected one. */
    public LoanStatus statusOn(LocalDate today) {
        if (closedOn != null) {
            return null;
        }
        if (dueOn == null) {
            return LoanStatus.NO_DUE_DATE;
        }
        return dueOn.isBefore(today) ? LoanStatus.OVERDUE : LoanStatus.ON_TIME;
    }

    public Integer getId() {
        return id;
    }

    public String getRecipient() {
        return recipient;
    }

    public LocalDate getLentOn() {
        return lentOn;
    }

    public LocalDate getDueOn() {
        return dueOn;
    }

    public String getNote() {
        return note;
    }

    public LocalDate getClosedOn() {
        return closedOn;
    }

    public LoanOutcome getOutcome() {
        return outcome;
    }

    public String getReturnNote() {
        return returnNote;
    }
}
