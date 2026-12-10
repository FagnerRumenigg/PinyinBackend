package org.fr.pinyin.mapper;

import java.util.ArrayList;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.domain.Wish;
import org.fr.pinyin.entity.WishEntity;
import org.springframework.stereotype.Component;

@Component
public class WishMapper {

    /** Writes over the entity, so that the one the persistence tracks is kept. */
    public WishEntity write(Wish wish, WishEntity entity) {
        entity.setTitle(wish.getTitle());
        entity.setSearchTitle(SearchText.normalize(wish.getTitle()));
        entity.setAuthors(new ArrayList<>(wish.getAuthors()));
        entity.setDesiredEdition(wish.getDesiredEdition());
        entity.setLink(wish.getLink());
        entity.setNote(wish.getNote());
        entity.setCoverColor(wish.getCoverColor());
        entity.setCreatedAt(wish.getCreatedAt());
        entity.setStatus(wish.getStatus());
        entity.setCopyId(wish.getCopyId());
        return entity;
    }

    public Wish toDomain(WishEntity entity) {
        Wish wish = new Wish(entity.getId(), entity.getTitle(), entity.getCoverColor(), entity.getCreatedAt(),
                entity.getStatus(), entity.getCopyId());
        wish.describe(entity.getAuthors(), entity.getDesiredEdition(), entity.getLink(), entity.getNote());
        return wish;
    }
}
