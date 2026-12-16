package org.fr.pinyin.repository;

import java.util.Collection;
import java.util.List;
import org.fr.pinyin.domain.WishStatus;
import org.fr.pinyin.entity.WishEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WishRepository extends JpaRepository<WishEntity, Integer> {

    @Query("""
            select wish from WishEntity wish
            where wish.status = :status and wish.searchTitle like :titlePattern escape '\\'
            """)
    Page<WishEntity> search(
            @Param("status") WishStatus status, @Param("titlePattern") String titlePattern, Pageable pageable);

    @Query("select new org.fr.pinyin.repository.StatusCount(wish.status, count(wish)) from WishEntity wish group by wish.status")
    List<StatusCount> countByStatus();

    /** The wishes that had become one of these copies are pending again. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update WishEntity wish
            set wish.status = org.fr.pinyin.domain.WishStatus.PENDING, wish.copyId = null
            where wish.copyId in :copyIds
            """)
    void reopenFulfilledBy(@Param("copyIds") Collection<Integer> copyIds);
}
