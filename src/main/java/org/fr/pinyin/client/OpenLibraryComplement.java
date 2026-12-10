package org.fr.pinyin.client;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.fr.pinyin.domain.CoverImage;
import org.fr.pinyin.domain.Isbn;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Covers and authors from Open Library. */
@Component
class OpenLibraryComplement implements CatalogComplement {

    private static final Logger LOG = LoggerFactory.getLogger(OpenLibraryComplement.class);

    private final RestClient search;
    private final RestClient covers;

    OpenLibraryComplement(@Value("${pinyin.catalog.open-library-url}") String searchUrl,
            @Value("${pinyin.catalog.open-library-covers-url}") String coversUrl) {
        this.search = CatalogHttp.client(searchUrl);
        this.covers = CatalogHttp.client(coversUrl);
    }

    @Override
    public List<String> authorsOf(Isbn isbn) {
        try {
            Result result = search.get()
                    .uri("/search.json?isbn={isbn}&fields=author_name&limit=1", isbn.value())
                    .retrieve()
                    .body(Result.class);
            return authorsIn(result);
        } catch (RestClientException failure) {
            LOG.warn("Não foi possível consultar os autores na Open Library", failure);
            return List.of();
        }
    }

    @Override
    public Optional<CoverImage> coverOf(Isbn isbn) {
        try {
            // "default=false" asks for a 404, instead of a blank picture, when there is no cover
            return covers.get()
                    .uri("/b/isbn/{isbn}-L.jpg?default=false", isbn.value())
                    .exchange((request, response) -> response.getStatusCode().is2xxSuccessful()
                            ? read(response.getBody())
                            : Optional.<CoverImage>empty());
        } catch (RestClientException failure) {
            LOG.warn("Não foi possível baixar a capa da Open Library", failure);
            return Optional.empty();
        }
    }

    @Override
    public String name() {
        return "Open Library";
    }

    /** Anything that is not an acceptable image counts as no cover. */
    private Optional<CoverImage> read(InputStream body) throws IOException {
        byte[] content = body.readNBytes(CoverImage.MAXIMUM_BYTES + 1);
        try {
            return Optional.of(new CoverImage(content));
        } catch (IllegalArgumentException notACover) {
            return Optional.empty();
        }
    }

    private List<String> authorsIn(Result result) {
        if (result == null || result.docs() == null || result.docs().isEmpty()) {
            return List.of();
        }
        List<String> names = result.docs().getFirst().author_name();
        if (names == null) {
            return List.of();
        }
        // Open Library writes "[author not identified]" when it does not know
        return names.stream()
                .filter(Objects::nonNull)
                .map(String::strip)
                .filter(name -> !name.isEmpty() && !name.startsWith("["))
                .toList();
    }

    private record Result(List<Document> docs) {
    }

    private record Document(List<String> author_name) {
    }
}
