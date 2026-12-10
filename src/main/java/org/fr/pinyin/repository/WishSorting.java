package org.fr.pinyin.repository;

import org.fr.pinyin.domain.WishOrder;
import org.springframework.data.domain.Sort;

public final class WishSorting {

    private WishSorting() {
    }

    /** The id comes last in every order, so that pages never repeat or skip a wish. */
    public static Sort of(WishOrder order) {
        return switch (order) {
            case NEWEST -> Sort.by(Sort.Direction.DESC, "id");
            case OLDEST -> Sort.by("id");
            case TITLE -> Sort.by("searchTitle", "id");
        };
    }
}
