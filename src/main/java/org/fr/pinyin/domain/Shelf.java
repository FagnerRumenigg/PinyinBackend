package org.fr.pinyin.domain;

/** A piece of furniture with levels, where the owner of the library keeps copies. */
public class Shelf {

    private final Integer id;
    private String name;

    public Shelf(String name) {
        this(null, name);
    }

    public Shelf(Integer id, String name) {
        this.id = id;
        rename(name);
    }

    public void rename(String name) {
        this.name = Require.text(name, "A estante precisa de um nome.");
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
