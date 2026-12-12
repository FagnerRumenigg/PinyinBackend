package org.fr.pinyin.repository;

import java.util.List;
import java.util.Optional;
import org.fr.pinyin.entity.ShelfCopyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShelfCopyRepository extends JpaRepository<ShelfCopyEntity, Integer> {

    /** The copies of a shelf that are still in the library, level by level and in their places. */
    @Query("""
            select placement from ShelfCopyEntity placement
            join fetch placement.copy copy
            join fetch copy.edition edition
            join fetch edition.work
            where placement.row.shelf.id = :shelfId and
            """ + CopyRepository.IN_COLLECTION + """
            order by placement.row.position, placement.position
            """)
    List<ShelfCopyEntity> findInLibraryOf(@Param("shelfId") Integer shelfId);

    @Query("""
            select count(placement) from ShelfCopyEntity placement
            join placement.copy copy
            where placement.row.shelf.id = :shelfId and
            """ + CopyRepository.IN_COLLECTION)
    int countInLibraryOf(@Param("shelfId") Integer shelfId);

    /** The next free place at the end of a level. */
    @Query("select coalesce(max(placement.position), 0) + 1 from ShelfCopyEntity placement where placement.row.id = :rowId")
    int nextPositionIn(@Param("rowId") Integer rowId);

    /** The copy that stands right after a place of a level. */
    Optional<ShelfCopyEntity> findFirstByRowIdAndPositionGreaterThanOrderByPosition(Integer rowId, int position);

    /** Leaves without a shelf the copies of a level that is going away. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from ShelfCopyEntity placement where placement.row.id = :rowId")
    void deleteOnRow(@Param("rowId") Integer rowId);

    /** Leaves without a shelf the copies of a shelf that is going away. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            delete from ShelfCopyEntity placement
            where placement.row.id in (select row.id from ShelfRowEntity row where row.shelf.id = :shelfId)
            """)
    void deleteOnShelf(@Param("shelfId") Integer shelfId);
}
