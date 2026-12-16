package org.fr.pinyin.domain;

import java.util.ArrayList;
import java.util.List;

public class Work {

    private final Integer id;
    private String title;
    private final List<String> authors = new ArrayList<>();
    private WorkType type;

    public Work(String title) {
        this(null, title);
    }

    public Work(Integer id, String title) {
        this.id = id;
        rename(title);
    }

    public void rename(String title) {
        this.title = Require.text(title, "O título é obrigatório.");
    }

    public void classifyAs(WorkType type) {
        this.type = type;
    }

    public void creditTo(List<String> authors) {
        this.authors.clear();
        this.authors.addAll(authors);
    }

    /** Credits the new name where the old one was, once only, ignoring case and accents. */
    public void renameAuthor(String from, String to) {
        List<String> renamed = new ArrayList<>();
        for (String author : authors) {
            String name = isSame(author, from) ? to : author;
            if (renamed.stream().noneMatch(credited -> isSame(credited, name))) {
                renamed.add(name);
            } else if (isSame(name, to)) {
                renamed.replaceAll(credited -> isSame(credited, to) ? to : credited);
            }
        }
        creditTo(renamed);
    }

    public void dropAuthor(String name) {
        authors.removeIf(author -> isSame(author, name));
    }

    private static boolean isSame(String first, String second) {
        return SearchText.normalize(first).equals(SearchText.normalize(second));
    }

    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public WorkType getType() {
        return type;
    }

    public List<String> getAuthors() {
        return List.copyOf(authors);
    }
}
