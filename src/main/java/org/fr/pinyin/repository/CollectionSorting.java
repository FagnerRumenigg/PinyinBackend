package org.fr.pinyin.repository;

import org.fr.pinyin.domain.CollectionOrder;
import org.springframework.data.domain.Sort;

public final class CollectionSorting {

    private CollectionSorting() {
    }

    public static Sort of(CollectionOrder order) {
        return switch (order) {
            case NAME -> Sort.by("searchName");
            case NAME_DESC -> Sort.by(Sort.Direction.DESC, "searchName");
            case NEWEST -> Sort.by(Sort.Direction.DESC, "id");
        };
    }
}
