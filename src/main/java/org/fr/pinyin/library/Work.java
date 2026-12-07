package org.fr.pinyin.library;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import java.util.ArrayList;
import java.util.List;
import org.springframework.util.Assert;

@Entity
public class Work {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;

    @Enumerated(EnumType.STRING)
    private WorkType type;

    @ElementCollection
    @CollectionTable(name = "work_author", joinColumns = @JoinColumn(name = "work_id"))
    @OrderColumn(name = "position")
    @Column(name = "name")
    private List<String> authors = new ArrayList<>();

    protected Work() {
    }

    public Work(String title) {
        Assert.hasText(title, "O título é obrigatório.");
        this.title = title.strip();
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
