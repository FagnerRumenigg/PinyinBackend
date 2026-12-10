package org.fr.pinyin.mapper;

import org.fr.pinyin.domain.CatalogEdition;
import org.fr.pinyin.domain.CoverImage;
import org.fr.pinyin.dto.CatalogCoverResponse;
import org.fr.pinyin.dto.CatalogEditionResponse;
import org.springframework.stereotype.Component;

@Component
public class CatalogDtoMapper {

    public CatalogEditionResponse toResponse(CatalogEdition edition, CatalogCoverResponse cover) {
        return new CatalogEditionResponse(
                edition.isbn().value(), edition.title(), edition.authors(), edition.publisher(), cover);
    }

    public CatalogCoverResponse toResponse(CoverImage cover, String source) {
        return new CatalogCoverResponse(cover.format().mediaType(), cover.content(), source);
    }
}
