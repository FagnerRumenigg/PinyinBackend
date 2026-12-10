package org.fr.pinyin.mapper;

import org.fr.pinyin.domain.Wish;
import org.fr.pinyin.dto.WishRequest;
import org.fr.pinyin.dto.WishResponse;
import org.springframework.stereotype.Component;

@Component
public class WishDtoMapper {

    public void apply(WishRequest request, Wish wish) {
        wish.rename(request.title());
        wish.describe(request.authors(), request.desiredEdition(), request.link(), request.note());
    }

    public WishResponse toResponse(Wish wish) {
        return new WishResponse(wish.getId(), wish.getTitle(), wish.getAuthors(), wish.getDesiredEdition(),
                wish.getLink(), wish.getNote(), wish.getCoverColor(), wish.getStatus(), wish.getCreatedAt(),
                wish.getCopyId());
    }
}
