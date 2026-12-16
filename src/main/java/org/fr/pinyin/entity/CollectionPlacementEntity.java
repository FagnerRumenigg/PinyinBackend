package org.fr.pinyin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

/**
 * The place of a copy in the order of a collection. The rows are created and removed by
 * {@link CopyCollectionEntity}; only the position is written through here.
 */
@Entity
@Table(name = "collection_copy")
@IdClass(CollectionPlacementId.class)
public class CollectionPlacementEntity {

    // Named as the join table names them, so that Hibernate sees one column, not two
    @Id
    @Column(name = "collection_id")
    private Integer collectionId;

    @Id
    @Column(name = "copy_id")
    private Integer copyId;

    private Integer position;

    protected CollectionPlacementEntity() {
    }

    public Integer getCopyId() {
        return copyId;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }
}
