package org.fr.pinyin.domain;

public class Edition {

    private final Integer id;
    private final Work work;
    private final String fallbackCoverColor;
    private EditionDetails details = EditionDetails.empty();
    private String coverPath;
    private String coverColor;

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

    /**
     * @param coverPath  null to leave the edition without a picture
     * @param coverColor the predominant color of the picture, null when there is none
     */
    public void useCover(String coverPath, String coverColor) {
        this.coverPath = coverPath;
        this.coverColor = coverColor;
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

    public String getCoverColor() {
        return coverColor;
    }

    /** The color the book is shown with: the one of its picture, or the drawn one without it. */
    public String getColor() {
        return coverColor == null ? fallbackCoverColor : coverColor;
    }

    public String getFallbackCoverColor() {
        return fallbackCoverColor;
    }
}
