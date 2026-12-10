package org.fr.pinyin.domain;

import java.time.Instant;
import java.util.List;

/** A book the owner wants to buy: pending until it is acquired or given up. */
public class Wish {

    private final Integer id;
    private final String coverColor;
    private final Instant createdAt;
    private String title;
    private List<String> authors = List.of();
    private DesiredEdition desiredEdition;
    private String link;
    private String note;
    private WishStatus status;
    private Integer copyId;

    public Wish(String title, String coverColor, Instant createdAt) {
        this(null, title, coverColor, createdAt, WishStatus.PENDING, null);
    }

    public Wish(Integer id, String title, String coverColor, Instant createdAt, WishStatus status, Integer copyId) {
        this.id = id;
        this.coverColor = Require.text(coverColor, "O desejo precisa de uma cor de capa.");
        this.createdAt = Require.present(createdAt, "O desejo precisa de uma data.");
        this.status = Require.present(status, "O desejo precisa de uma situação.");
        this.copyId = copyId;
        rename(title);
    }

    public void rename(String title) {
        this.title = Require.text(title, "O desejo precisa de um título.");
    }

    public void describe(List<String> authors, DesiredEdition desiredEdition, String link, String note) {
        this.authors = List.copyOf(authors);
        this.desiredEdition = desiredEdition;
        this.link = link;
        this.note = note;
    }

    public boolean isPending() {
        return status == WishStatus.PENDING;
    }

    public void abandon() {
        status = WishStatus.ABANDONED;
    }

    public void resume() {
        status = WishStatus.PENDING;
    }

    public void fulfillWith(Integer copyId) {
        this.copyId = Require.present(copyId, "O desejo precisa do exemplar adquirido.");
        status = WishStatus.FULFILLED;
    }

    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public List<String> getAuthors() {
        return authors;
    }

    public DesiredEdition getDesiredEdition() {
        return desiredEdition;
    }

    public String getLink() {
        return link;
    }

    public String getNote() {
        return note;
    }

    public String getCoverColor() {
        return coverColor;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public WishStatus getStatus() {
        return status;
    }

    public Integer getCopyId() {
        return copyId;
    }
}
