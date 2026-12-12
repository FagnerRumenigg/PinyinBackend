package org.fr.pinyin.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shelf")
public class ShelfEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private String searchName;

    @OneToMany(mappedBy = "shelf", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    private List<ShelfRowEntity> rows = new ArrayList<>();

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSearchName() {
        return searchName;
    }

    public void setSearchName(String searchName) {
        this.searchName = searchName;
    }

    public List<ShelfRowEntity> getRows() {
        return rows;
    }

    /** A new level on top of the others. */
    public ShelfRowEntity addRow() {
        ShelfRowEntity row = new ShelfRowEntity(this, rows.size() + 1);
        rows.add(row);
        return row;
    }

    public void removeRow(ShelfRowEntity row) {
        rows.remove(row);
    }

    /** The levels that remain are numbered again, with no gap. */
    public void renumberRows() {
        for (int index = 0; index < rows.size(); index++) {
            rows.get(index).setPosition(index + 1);
        }
    }
}
