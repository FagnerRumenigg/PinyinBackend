package org.fr.pinyin.domain;

public class Edition {

    private final Integer id;
    private final Work work;
    private final String fallbackCoverColor;
    private EditionDetails details = EditionDetails.empty();
    private String coverPath;

    public Edition(Work work, String fallbackCoverColor) {
        this(null, work, fallbackCoverColor);
    }

    public Edition(Integer id, Work work, String fallbackCoverColor) {
        this.id = id;
        this.work = Require.present(work, "A edição precisa de uma obra.");
        this.fallbackCoverColor = Require.text(fallbackCoverColor, "A edição precisa de uma cor de capa.");
    }

    public void describe(EditionDetails details) {
        this.details = Require.present(details, "Os dados da edição são obrigatórios.");
    }

    public void useCover(String coverPath) {
        this.coverPath = coverPath;
    }

    public Integer getId() {
        return id;
    }

    public Work getWork() {
        return work;
    }

    public EditionDetails getDetails() {
        return details;
    }

    public String getCoverPath() {
        return coverPath;
    }

    public String getFallbackCoverColor() {
        return fallbackCoverColor;
    }
}
