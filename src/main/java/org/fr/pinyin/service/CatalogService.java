package org.fr.pinyin.service;

import org.fr.pinyin.client.CatalogComplement;
import org.fr.pinyin.client.CatalogProvider;
import org.fr.pinyin.domain.CatalogEdition;
import org.fr.pinyin.domain.Isbn;
import org.fr.pinyin.dto.CatalogCoverResponse;
import org.fr.pinyin.dto.CatalogEditionResponse;
import org.fr.pinyin.exception.CatalogEditionNotFoundException;
import org.fr.pinyin.exception.InvalidFieldException;
import org.fr.pinyin.mapper.CatalogDtoMapper;
import org.springframework.stereotype.Service;

/** Looks up an edition in the external catalogs. Nothing is saved here. */
@Service
public class CatalogService {

    private final CatalogProvider catalog;
    private final CatalogComplement complement;
    private final CatalogDtoMapper dtoMapper;

    public CatalogService(CatalogProvider catalog, CatalogComplement complement, CatalogDtoMapper dtoMapper) {
        this.catalog = catalog;
        this.complement = complement;
        this.dtoMapper = dtoMapper;
    }

    public CatalogEditionResponse findByIsbn(String value) {
        Isbn isbn = parse(value);
        CatalogEdition edition = catalog.findByIsbn(isbn)
                .orElseThrow(() -> new CatalogEditionNotFoundException(isbn));
        if (edition.authors().isEmpty()) {
            edition = edition.creditedTo(complement.authorsOf(isbn));
        }
        CatalogCoverResponse cover = complement.coverOf(isbn)
                .map(image -> dtoMapper.toResponse(image, complement.name()))
                .orElse(null);
        return dtoMapper.toResponse(edition, cover);
    }

    private Isbn parse(String value) {
        try {
            return new Isbn(value);
        } catch (IllegalArgumentException invalid) {
            throw new InvalidFieldException("isbn", invalid.getMessage());
        }
    }
}
