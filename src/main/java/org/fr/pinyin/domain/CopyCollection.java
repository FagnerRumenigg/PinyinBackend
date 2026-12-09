package org.fr.pinyin.domain;

/** A grouping of copies made by the owner of the library. */
public class CopyCollection {

    private final Integer id;
    private String name;
    private String description;

    public CopyCollection(String name) {
        this(null, name);
    }

    public CopyCollection(Integer id, String name) {
        this.id = id;
        rename(name);
    }

    public void rename(String name) {
        this.name = Require.text(name, "A coleção precisa de um nome.");
    }

    public void describe(String description) {
        this.description = description;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
