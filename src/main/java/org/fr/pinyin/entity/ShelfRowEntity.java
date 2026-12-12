package org.fr.pinyin.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "shelf_row")
public class ShelfRowEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shelf_id")
    private ShelfEntity shelf;

    private int position;

    protected ShelfRowEntity() {
    }

    public ShelfRowEntity(ShelfEntity shelf, int position) {
        this.shelf = shelf;
        this.position = position;
    }

    public Integer getId() {
        return id;
    }

    public ShelfEntity getShelf() {
        return shelf;
    }

    public int getPosition() {
        return position;
    }

    void setPosition(int position) {
        this.position = position;
    }
}
