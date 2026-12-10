package org.fr.pinyin.client;

import java.util.List;
import java.util.Optional;
import org.fr.pinyin.domain.CatalogEdition;
import org.fr.pinyin.domain.Isbn;
import org.fr.pinyin.exception.CatalogUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Brazilian editions, as registered at the CBL and published by BrasilAPI. */
@Component
class BrasilApiCatalog implements CatalogProvider {

    private final RestClient http;

    BrasilApiCatalog(@Value("${pinyin.catalog.brasil-api-url}") String baseUrl) {
        this.http = CatalogHttp.client(baseUrl);
    }

    @Override
    public Optional<CatalogEdition> findByIsbn(Isbn isbn) {
        try {
            Book book = http.get()
                    .uri("/api/isbn/v1/{isbn}?providers=cbl", isbn.value())
                    .retrieve()
                    .body(Book.class);
            return Optional.ofNullable(book)
                    .filter(found -> hasText(found.title()))
                    .map(found -> toEdition(isbn, found));
        } catch (HttpClientErrorException.NotFound | HttpClientErrorException.BadRequest unknown) {
            // A bad request is how BrasilAPI answers a number that is not a real ISBN
            return Optional.empty();
        } catch (RestClientException failure) {
            throw new CatalogUnavailableException(failure);
        }
    }

    private CatalogEdition toEdition(Isbn isbn, Book book) {
        List<String> authors = book.authors() == null
                ? List.of()
                : book.authors().stream().filter(BrasilApiCatalog::hasText).map(String::strip).distinct().toList();
        String publisher = hasText(book.publisher()) ? book.publisher().strip() : null;
        return new CatalogEdition(isbn, book.title().strip(), authors, publisher);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private record Book(String title, List<String> authors, String publisher) {
    }
}
