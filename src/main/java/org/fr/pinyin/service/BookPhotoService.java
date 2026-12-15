package org.fr.pinyin.service;

import java.util.List;
import org.fr.pinyin.client.BookImageReader;
import org.fr.pinyin.domain.BookReading;
import org.fr.pinyin.domain.CoverImage;
import org.fr.pinyin.dto.BookPhotoResponse;
import org.fr.pinyin.dto.CatalogEditionResponse;
import org.fr.pinyin.exception.CatalogEditionNotFoundException;
import org.fr.pinyin.exception.CatalogUnavailableException;
import org.fr.pinyin.exception.InvalidFieldException;
import org.springframework.stereotype.Service;

/** Registers nothing: reads the photo of a book and looks for its edition, to fill the registration. */
@Service
public class BookPhotoService {

    private final BookImageReader reader;
    private final AiKeyService aiKey;
    private final CatalogService catalog;

    public BookPhotoService(BookImageReader reader, AiKeyService aiKey, CatalogService catalog) {
        this.reader = reader;
        this.aiKey = aiKey;
        this.catalog = catalog;
    }

    public BookPhotoResponse read(byte[] content) {
        CoverImage photo = toPhoto(content);
        BookReading reading = reader.read(photo, aiKey.require());
        return new BookPhotoResponse(reading.title(), reading.authors(), reading.publisher(), reading.isbn(),
                reading.volume(), editionsOf(reading));
    }

    /** The ISBN is exact, so it goes first; the title is the way out when the ISBN is not known. */
    private List<CatalogEditionResponse> editionsOf(BookReading reading) {
        if (reading.hasIsbn()) {
            try {
                return List.of(catalog.findByIsbn(reading.isbn()));
            } catch (CatalogEditionNotFoundException | CatalogUnavailableException notFound) {
                // Falls back to the title, if there is one
            }
        }
        if (!reading.hasTitle()) {
            return List.of();
        }
        try {
            return catalog.searchByTitle(reading.title());
        } catch (CatalogUnavailableException unavailable) {
            return List.of();
        }
    }

    private CoverImage toPhoto(byte[] content) {
        try {
            return new CoverImage(content);
        } catch (IllegalArgumentException invalid) {
            throw new InvalidFieldException("photo", invalid.getMessage());
        }
    }
}
