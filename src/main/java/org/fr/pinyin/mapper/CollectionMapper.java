package org.fr.pinyin.mapper;

import org.fr.pinyin.domain.CopyCollection;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.entity.CopyCollectionEntity;
import org.springframework.stereotype.Component;

@Component
public class CollectionMapper {

    /** Writes over the entity, so that its copies are kept. */
    public CopyCollectionEntity write(CopyCollection collection, CopyCollectionEntity entity) {
        entity.setName(collection.getName());
        entity.setSearchName(SearchText.normalize(collection.getName()));
        entity.setDescription(collection.getDescription());
        return entity;
    }

    public CopyCollection toDomain(CopyCollectionEntity entity) {
        CopyCollection collection = new CopyCollection(entity.getId(), entity.getName());
        collection.describe(entity.getDescription());
        return collection;
    }
}
