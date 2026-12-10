package org.fr.pinyin.service;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.fr.pinyin.client.CatalogComplement;
import org.fr.pinyin.client.CatalogMatch;
import org.fr.pinyin.client.CatalogProvider;
import org.fr.pinyin.client.TitleCatalog;
import org.fr.pinyin.domain.CatalogEdition;
import org.fr.pinyin.domain.Isbn;
import org.fr.pinyin.dto.CatalogCoverResponse;
import org.fr.pinyin.dto.CatalogEditionResponse;
import org.fr.pinyin.exception.CatalogEditionNotFoundException;
import org.fr.pinyin.exception.InvalidFieldException;
import org.fr.pinyin.mapper.CatalogDtoMapper;
import org.springframework.stereotype.Service;

/** Looks up editions in the external catalogs. Nothing is saved here. */
@Service
public class CatalogService {

    private final CatalogProvider catalog;
    private final CatalogComplement complement;
    private final TitleCatalog titles;
    private final CatalogDtoMapper dtoMapper;

    public CatalogService(CatalogProvider catalog, CatalogComplement complement, TitleCatalog titles,
            CatalogDtoMapper dtoMapper) {
        this.catalog = catalog;
        this.complement = complement;
        this.titles = titles;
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

    public List<CatalogEditionResponse> searchByTitle(String title) {
        List<CatalogMatch> matches = titles.searchByTitle(title);
        List<Future<CatalogEditionResponse>> responses;
        // The covers are downloaded together, so that the search takes about as long as the slowest one
        try (ExecutorService downloads = Executors.newVirtualThreadPerTaskExecutor()) {
            responses = matches.stream()
                    .map(match -> downloads.submit(() -> withCover(match)))
                    .toList();
        }
        return responses.stream().map(Future::resultNow).toList();
    }

    private CatalogEditionResponse withCover(CatalogMatch match) {
        CatalogCoverResponse cover = titles.coverOf(match)
                .map(image -> dtoMapper.toResponse(image, titles.name()))
                .orElse(null);
        return dtoMapper.toResponse(match.edition(), cover);
    }

    private Isbn parse(String value) {
        try {
            return new Isbn(value);
        } catch (IllegalArgumentException invalid) {
            throw new InvalidFieldException("isbn", invalid.getMessage());
        }
    }
}
