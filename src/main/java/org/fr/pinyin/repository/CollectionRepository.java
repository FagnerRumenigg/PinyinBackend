package org.fr.pinyin.repository;

import java.util.List;
import org.fr.pinyin.entity.CopyCollectionEntity;
import org.fr.pinyin.entity.CopyEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CollectionRepository extends JpaRepository<CopyCollectionEntity, Integer> {

    @Query("""
            select collection from CopyCollectionEntity collection
            where collection.searchName like :namePattern escape '\\'
                and (:onlyIds = false or collection.id in :ids)
            """)
    Page<CopyCollectionEntity> search(
            @Param("namePattern") String namePattern,
            @Param("onlyIds") boolean onlyIds,
            @Param("ids") List<Integer> ids,
            Pageable pageable);

    boolean existsBySearchName(String searchName);

    boolean existsBySearchNameAndIdNot(String searchName, Integer id);

    /** The copies of a collection that are still in the library, the last registered first. */
    @Query("""
            select copy from CopyCollectionEntity collection
            join collection.copies copy
            where collection.id = :id and
            """ + CopyRepository.IN_COLLECTION + """
            order by copy.id desc
            """)
    List<CopyEntity> findCopiesInLibrary(@Param("id") Integer id);

    @Query("""
            select collection from CopyCollectionEntity collection
            join collection.copies copy
            where copy.id = :copyId
            """)
    List<CopyCollectionEntity> findByCopyId(@Param("copyId") Integer copyId);

    @Query("""
            select new org.fr.pinyin.repository.Membership(copy.id, collection.id, collection.name)
            from CopyCollectionEntity collection
            join collection.copies copy
            where copy.id in :copyIds
            order by collection.searchName
            """)
    List<Membership> findMemberships(@Param("copyIds") List<Integer> copyIds);
}
