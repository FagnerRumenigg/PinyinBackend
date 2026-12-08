package org.fr.pinyin.repository;

import java.util.List;
import org.fr.pinyin.entity.CopyEntity;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CopyRepository extends JpaRepository<CopyEntity, Integer> {

    /** Condition for a copy, under the alias "copy", that did not leave the collection. */
    String IN_COLLECTION = """
            not exists (
                select removal.id from CopyRemovalEntity removal
                where removal.copy = copy and removal.restoredAt is null)
            """;

    /** The order comes with the page, see {@link CopySorting}. */
    @Query(value = """
            select copy from CopyEntity copy
            join fetch copy.edition edition
            join fetch edition.work work
            where (work.searchTitle like :titlePattern escape '\\' or edition.isbn = :isbn) and
            """ + IN_COLLECTION,
            countQuery = """
            select count(copy) from CopyEntity copy
            where (copy.edition.work.searchTitle like :titlePattern escape '\\' or copy.edition.isbn = :isbn) and
            """ + IN_COLLECTION)
    Page<CopyEntity> search(
            @Param("titlePattern") String titlePattern, @Param("isbn") String isbn, Pageable pageable);

    /** One copy per series, the last one registered, in alphabetical order of series. */
    @Query("""
            select copy from CopyEntity copy
            join fetch copy.edition edition
            join fetch edition.work
            where copy.id in (
                select max(other.id) from CopyEntity other
                where other.edition.searchSeries like :seriesPattern escape '\\'
                    and not exists (
                        select removal.id from CopyRemovalEntity removal
                        where removal.copy = other and removal.restoredAt is null)
                group by other.edition.searchSeries)
            order by edition.searchSeries
            """)
    List<CopyEntity> findLatestOfEachSeries(@Param("seriesPattern") String seriesPattern, Limit limit);
}
