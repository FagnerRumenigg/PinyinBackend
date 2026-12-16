package org.fr.pinyin.repository;

import java.util.Collection;
import java.util.Optional;
import org.fr.pinyin.domain.RemovalReason;
import org.fr.pinyin.entity.CopyRemovalEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** An open removal is one whose copy was not restored: it is out of the collection. */
public interface CopyRemovalRepository extends JpaRepository<CopyRemovalEntity, Integer> {

    Optional<CopyRemovalEntity> findByCopyIdAndRestoredAtIsNull(Integer copyId);

    boolean existsByCopyIdAndRestoredAtIsNull(Integer copyId);

    /** The order comes with the page, see {@link RemovalSorting}. */
    @Query(value = """
            select removal from CopyRemovalEntity removal
            join fetch removal.copy copy
            join fetch copy.edition edition
            join fetch edition.work work
            where removal.restoredAt is null
                and work.searchTitle like :titlePattern escape '\\'
                and (:reason is null or removal.reason = :reason)
            """,
            countQuery = """
            select count(removal) from CopyRemovalEntity removal
            where removal.restoredAt is null
                and removal.copy.edition.work.searchTitle like :titlePattern escape '\\'
                and (:reason is null or removal.reason = :reason)
            """)
    Page<CopyRemovalEntity> searchOpen(
            @Param("titlePattern") String titlePattern, @Param("reason") RemovalReason reason, Pageable pageable);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from CopyRemovalEntity removal where removal.copy.id in :copyIds")
    void deleteOfCopies(@Param("copyIds") Collection<Integer> copyIds);
}
