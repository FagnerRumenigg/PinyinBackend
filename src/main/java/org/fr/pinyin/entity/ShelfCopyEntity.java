package org.fr.pinyin.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/** Where a copy is: on which level, and in which place of it. */
@Entity
@Table(name = "shelf_copy")
public class ShelfCopyEntity {

    @Id
    private Integer copyId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "copy_id")
    private CopyEntity copy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "row_id")
    private ShelfRowEntity row;

    private int position;

    private boolean startsPile;

    protected ShelfCopyEntity() {
    }

    public ShelfCopyEntity(CopyEntity copy, ShelfRowEntity row, int position) {
        this.copy = copy;
        this.row = row;
        this.position = position;
    }

    public CopyEntity getCopy() {
        return copy;
    }

    public ShelfRowEntity getRow() {
        return row;
    }

    public int getPosition() {
        return position;
    }

    public boolean isStartsPile() {
        return startsPile;
    }

    public void setStartsPile(boolean startsPile) {
        this.startsPile = startsPile;
    }

    public void moveTo(ShelfRowEntity row, int position) {
        this.row = row;
        this.position = position;
    }
}
