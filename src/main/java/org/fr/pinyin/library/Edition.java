package org.fr.pinyin.library;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import org.springframework.util.Assert;

@Entity
public class Edition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "work_id")
    private Work work;

    private String publisher;
    private String language;
    private String format;
    private Isbn isbn;
    private String series;
    private Volume volume = Volume.unknown();
    private String coverPath;
    private String fallbackCoverColor;

    protected Edition() {
    }

    public Edition(Work work, String fallbackCoverColor) {
        Assert.notNull(work, "A edição precisa de uma obra.");
        Assert.hasText(fallbackCoverColor, "A edição precisa de uma cor de capa.");
        this.work = work;
        this.fallbackCoverColor = fallbackCoverColor;
    }

    public void describe(EditionDetails details) {
        publisher = details.publisher();
        language = details.language();
        format = details.format();
        isbn = details.isbn();
        series = details.series();
        volume = details.volume();
    }

    public Integer getId() {
        return id;
    }

    public Work getWork() {
        return work;
    }

    public EditionDetails getDetails() {
        return new EditionDetails(publisher, language, format, isbn, series, volume);
    }

    public String getCoverPath() {
        return coverPath;
    }

    public String getFallbackCoverColor() {
        return fallbackCoverColor;
    }
}
