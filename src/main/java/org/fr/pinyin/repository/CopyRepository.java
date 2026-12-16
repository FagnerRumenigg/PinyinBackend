package org.fr.pinyin.repository;

import java.util.List;
import java.util.Set;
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

    /** What was typed and, optionally, the collection to look in or to leave out, and whether on no shelf. */
    String MATCHES = """
            (copy.edition.work.searchTitle like :titlePattern escape '\\' or copy.edition.isbn = :isbn
                or copy.edition.work.id in :authorWorkIds)
            and (:collectionId is null or exists (
                select chosen.id from CopyCollectionEntity chosen join chosen.copies member
                where chosen.id = :collectionId and member = copy))
            and (:excludedCollectionId is null or not exists (
                select excluded.id from CopyCollectionEntity excluded join excluded.copies other
                where excluded.id = :excludedCollectionId and other = copy))
            and (:unplaced = false or not exists (
                select placement.copyId from ShelfCopyEntity placement
                where placement.copy = copy))
            and (:lent is null
                or (:lent = true and exists (
                    select loan.id from LoanEntity loan
                    where loan.copy = copy and loan.closedOn is null))
                or (:lent = false and not exists (
                    select loan.id from LoanEntity loan
                    where loan.copy = copy and loan.closedOn is null)))
            and
            """ + IN_COLLECTION;

    /**
     * The order of the user, under the aliases "placed", "edition", "work" and "copy". What was never
     * placed comes at the end, as it would stand on a shelf.
     */
    String MANUAL_ORDER = """

            order by case when placed.position is null then 1 else 0 end, placed.position,
                coalesce(edition.searchSeries, work.searchTitle), edition.searchEditionName, edition.volume, work.searchTitle, copy.id
            """;

    /** The copies of one collection in the order of the user; the page brings no order of its own. */
    @Query(value = """
            select copy from CopyEntity copy
            join fetch copy.edition edition
            join fetch edition.work work
            join CollectionPlacementEntity placed
                on placed.copyId = copy.id and placed.collectionId = :collectionId
            where
            """ + MATCHES + MANUAL_ORDER,
            countQuery = """
            select count(copy) from CopyEntity copy
            where
            """ + MATCHES)
    Page<CopyEntity> searchInManualOrder(
            @Param("titlePattern") String titlePattern,
            @Param("isbn") String isbn,
            @Param("authorWorkIds") List<Integer> authorWorkIds,
            @Param("collectionId") Integer collectionId,
            @Param("excludedCollectionId") Integer excludedCollectionId,
            @Param("lent") Boolean lent,
            @Param("unplaced") boolean unplaced,
            Pageable pageable);

    /** The order comes with the page, see {@link CopySorting}. */
    @Query(value = """
            select copy from CopyEntity copy
            join fetch copy.edition edition
            join fetch edition.work work
            where
            """ + MATCHES,
            countQuery = """
            select count(copy) from CopyEntity copy
            where
            """ + MATCHES)
    Page<CopyEntity> search(
            @Param("titlePattern") String titlePattern,
            @Param("isbn") String isbn,
            @Param("authorWorkIds") List<Integer> authorWorkIds,
            @Param("collectionId") Integer collectionId,
            @Param("excludedCollectionId") Integer excludedCollectionId,
            @Param("lent") Boolean lent,
            @Param("unplaced") boolean unplaced,
            Pageable pageable);

    /** Every copy that matches, in the order they would stand on a shelf. */
    @Query("""
            select new org.fr.pinyin.repository.CopyMark(copy.id, work.id, edition.series, edition.editionName)
            from CopyEntity copy
            join copy.edition edition
            join edition.work work
            where
            """ + MATCHES + """

            order by case when edition.searchSeries is null then 1 else 0 end,
                edition.searchSeries, edition.searchEditionName, edition.volume, work.searchTitle, copy.id
            """)
    List<CopyMark> findMarks(
            @Param("titlePattern") String titlePattern,
            @Param("isbn") String isbn,
            @Param("authorWorkIds") List<Integer> authorWorkIds,
            @Param("collectionId") Integer collectionId,
            @Param("excludedCollectionId") Integer excludedCollectionId,
            @Param("lent") Boolean lent,
            @Param("unplaced") boolean unplaced);

    boolean existsByEditionId(Integer editionId);

    /** Every volume of every series, in the order they were registered. */
    @Query("""
            select copy from CopyEntity copy
            join fetch copy.edition edition
            join fetch edition.work
            where edition.searchSeries is not null
            order by copy.id
            """)
    List<CopyEntity> findAllInSeries();

    @Query("""
            select copy from CopyEntity copy
            join fetch copy.edition edition
            join fetch edition.work
            where edition.searchSeries = :series
            order by copy.id
            """)
    List<CopyEntity> findBySeries(@Param("series") String searchSeries);

    @Query("""
            select new org.fr.pinyin.repository.AuthorCredit(work.id, author)
            from WorkEntity work join work.authors author
            order by work.id
            """)
    List<AuthorCredit> findAuthorCredits();

    /** The volumes of a series that are in the collection, up to the last one asked for. */
    @Query("""
            select copy.edition.volume from CopyEntity copy
            where copy.edition.searchSeries = :series
                and coalesce(copy.edition.searchEditionName, '') = :editionName
                and copy.edition.volume between 1 and :last
                and
            """ + IN_COLLECTION)
    Set<Integer> findVolumesOfSeries(
            @Param("series") String series, @Param("editionName") String editionName, @Param("last") int last);

    /** One copy per series and edition, the last one registered, in alphabetical order. */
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
                group by other.edition.searchSeries, other.edition.searchEditionName)
            order by edition.searchSeries, edition.searchEditionName
            """)
    List<CopyEntity> findLatestOfEachSeries(@Param("seriesPattern") String seriesPattern, Limit limit);
}
