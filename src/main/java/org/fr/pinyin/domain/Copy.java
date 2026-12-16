package org.fr.pinyin.domain;

import java.math.BigDecimal;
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
    private String purchasePlace;
    private BigDecimal price;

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

    public void boughtAt(String purchasePlace) {
        this.purchasePlace = purchasePlace;
    }

    /** What was paid for the copy. */
    public void recordPrice(BigDecimal price) {
        if (price != null && price.signum() < 0) {
            throw new IllegalArgumentException("O preço não pode ser negativo.");
        }
        this.price = price;
    }

    public String getPurchasePlace() {
        return purchasePlace;
    }

    public BigDecimal getPrice() {
        return price;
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
