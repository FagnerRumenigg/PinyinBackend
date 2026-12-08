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

    /** Copies of a series stay together, ordered by volume. */
    @Query(value = """
            select copy from CopyEntity copy
            join fetch copy.edition edition
            join fetch edition.work work
            where work.searchTitle like :titlePattern escape '\\' or edition.isbn = :isbn
            order by coalesce(edition.searchSeries, work.searchTitle), edition.volume, work.searchTitle, copy.id
            """,
            countQuery = """
            select count(copy) from CopyEntity copy
            where copy.edition.work.searchTitle like :titlePattern escape '\\' or copy.edition.isbn = :isbn
            """)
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
                group by other.edition.searchSeries)
            order by edition.searchSeries
            """)
    List<CopyEntity> findLatestOfEachSeries(@Param("seriesPattern") String seriesPattern, Limit limit);
}
