package org.fr.pinyin.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import org.fr.pinyin.domain.LoanOutcome;

@Entity
@Table(name = "loan")
public class LoanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "copy_id")
    private CopyEntity copy;

    private String recipient;

    private String searchRecipient;

    private LocalDate lentOn;

    private LocalDate dueOn;

    private String note;

    private LocalDate closedOn;

    @Enumerated(EnumType.STRING)
    private LoanOutcome outcome;

    private String returnNote;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public CopyEntity getCopy() {
        return copy;
    }

    public void setCopy(CopyEntity copy) {
        this.copy = copy;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public String getSearchRecipient() {
        return searchRecipient;
    }

    public void setSearchRecipient(String searchRecipient) {
        this.searchRecipient = searchRecipient;
    }

    public LocalDate getLentOn() {
        return lentOn;
    }

    public void setLentOn(LocalDate lentOn) {
        this.lentOn = lentOn;
    }

    public LocalDate getDueOn() {
        return dueOn;
    }

    public void setDueOn(LocalDate dueOn) {
        this.dueOn = dueOn;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDate getClosedOn() {
        return closedOn;
    }

    public void setClosedOn(LocalDate closedOn) {
        this.closedOn = closedOn;
    }

    public LoanOutcome getOutcome() {
        return outcome;
    }

    public void setOutcome(LoanOutcome outcome) {
        this.outcome = outcome;
    }

    public String getReturnNote() {
        return returnNote;
    }

    public void setReturnNote(String returnNote) {
        this.returnNote = returnNote;
    }
}
