package org.fr.pinyin.repository;

import java.util.List;
import org.fr.pinyin.entity.CollectionPlacementEntity;
import org.fr.pinyin.entity.CollectionPlacementId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CollectionPlacementRepository
        extends JpaRepository<CollectionPlacementEntity, CollectionPlacementId> {

    /** The copies of a collection that are still in the library, in the order of the user. */
    @Query("""
            select placed from CollectionPlacementEntity placed
            join CopyEntity copy on copy.id = placed.copyId
            join copy.edition edition
            join edition.work work
            where placed.collectionId = :collectionId and
            """ + CopyRepository.IN_COLLECTION + CopyRepository.MANUAL_ORDER)
    List<CollectionPlacementEntity> findInOrder(@Param("collectionId") Integer collectionId);
}
