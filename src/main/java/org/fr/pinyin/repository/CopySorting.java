package org.fr.pinyin.repository;

import org.fr.pinyin.domain.CopyOrder;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.JpaSort;

/** How each order is written for {@link CopyRepository#search}, using the aliases of its query. */
public final class CopySorting {

    private CopySorting() {
    }

    /** The id comes last in every order, so that pages never repeat or skip a copy. */
    public static Sort of(CopyOrder order) {
        return switch (order) {
            case SHELF -> JpaSort.unsafe(
                            "coalesce(edition.searchSeries, work.searchTitle)")
                    .andUnsafe(Sort.Direction.ASC,
                            "edition.searchEditionName", "edition.volume", "work.searchTitle", "copy.id");
            case TITLE -> JpaSort.unsafe("work.searchTitle", "copy.id");
            case TITLE_DESC -> JpaSort.unsafe(Sort.Direction.DESC, "work.searchTitle", "copy.id");
            case NEWEST -> JpaSort.unsafe(Sort.Direction.DESC, "copy.id");
            // Written in the query itself, see CopyRepository#searchInManualOrder
            case MANUAL -> Sort.unsorted();
        };
    }
}
