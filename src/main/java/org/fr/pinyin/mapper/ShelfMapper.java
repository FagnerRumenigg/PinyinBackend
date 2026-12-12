package org.fr.pinyin.mapper;

import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.domain.Shelf;
import org.fr.pinyin.entity.ShelfEntity;
import org.springframework.stereotype.Component;

@Component
public class ShelfMapper {

    /** Writes over the entity, so that its levels are kept. */
    public ShelfEntity write(Shelf shelf, ShelfEntity entity) {
        entity.setName(shelf.getName());
        entity.setSearchName(SearchText.normalize(shelf.getName()));
        return entity;
    }

    public Shelf toDomain(ShelfEntity entity) {
        return new Shelf(entity.getId(), entity.getName());
    }
}
