package org.fr.pinyin.repository;

import org.fr.pinyin.domain.RemovalOrder;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.JpaSort;

/** How each order is written for {@link CopyRemovalRepository#searchOpen}, using the aliases of its query. */
public final class RemovalSorting {

    private RemovalSorting() {
    }

    /** The id comes last in every order, so that pages never repeat or skip a removal. */
    public static Sort of(RemovalOrder order) {
        return switch (order) {
            case RECENT -> JpaSort.unsafe(Sort.Direction.DESC, "removal.removedOn", "removal.id");
            case OLDEST -> JpaSort.unsafe("removal.removedOn", "removal.id");
            case TITLE -> JpaSort.unsafe("work.searchTitle", "removal.id");
        };
    }
}
