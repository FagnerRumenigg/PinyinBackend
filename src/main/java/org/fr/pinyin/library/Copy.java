package org.fr.pinyin.library;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.Instant;
import java.time.LocalDate;
import org.springframework.util.Assert;

/**
 * A physical item of an edition in the collection.
 */
@Entity
public class Copy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "edition_id")
    private Edition edition;

    private LocalDate acquiredOn;
    private String notes;
    private Instant createdAt;

    protected Copy() {
    }

    public Copy(Edition edition, Instant createdAt) {
        Assert.notNull(edition, "O exemplar precisa de uma edição.");
        Assert.notNull(createdAt, "O exemplar precisa da data de cadastro.");
        this.edition = edition;
        this.createdAt = createdAt;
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
