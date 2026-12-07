package org.fr.pinyin.domain;

import java.time.Instant;
import java.time.LocalDate;

/**
 * A physical item of an edition in the collection.
 */
public class Copy {

    private final Integer id;
    private final Edition edition;
    private final Instant createdAt;
    private LocalDate acquiredOn;
    private String notes;

    public Copy(Edition edition, Instant createdAt) {
        this(null, edition, createdAt);
    }

    public Copy(Integer id, Edition edition, Instant createdAt) {
        this.id = id;
        this.edition = Require.present(edition, "O exemplar precisa de uma edição.");
        this.createdAt = Require.present(createdAt, "O exemplar precisa da data de cadastro.");
    }

    public void recordAcquisition(LocalDate acquiredOn) {
        this.acquiredOn = acquiredOn;
    }

    public void annotate(String notes) {
        this.notes = notes;
    }

    public Integer getId() {
        return id;
    }

    public Edition getEdition() {
        return edition;
    }

    public LocalDate getAcquiredOn() {
        return acquiredOn;
    }

    public String getNotes() {
        return notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
