package org.fr.pinyin.domain;

import java.time.Instant;
import java.time.LocalDate;

/**
 * A departure of a copy from the collection. It is closed when the copy is restored.
 */
public class Removal {

    private final Integer id;
    private final LocalDate removedOn;
    private final RemovalReason reason;
    private final String note;
    private Instant restoredAt;

    public Removal(LocalDate removedOn, RemovalReason reason, String note) {
        this(null, removedOn, reason, note, null);
    }

    public Removal(Integer id, LocalDate removedOn, RemovalReason reason, String note, Instant restoredAt) {
        this.id = id;
        this.removedOn = Require.present(removedOn, "A saída precisa de uma data.");
        this.reason = reason;
        this.note = note;
        this.restoredAt = restoredAt;
    }

    public void restore(Instant moment) {
        if (restoredAt != null) {
            throw new IllegalStateException("Esta saída já foi desfeita.");
        }
        restoredAt = Require.present(moment, "A restauração precisa do momento.");
    }

    public Integer getId() {
        return id;
    }

    public LocalDate getRemovedOn() {
        return removedOn;
    }

    public RemovalReason getReason() {
        return reason;
    }

    public String getNote() {
        return note;
    }

    public Instant getRestoredAt() {
        return restoredAt;
    }
}
