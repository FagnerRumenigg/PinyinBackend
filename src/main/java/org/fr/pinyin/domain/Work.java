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
