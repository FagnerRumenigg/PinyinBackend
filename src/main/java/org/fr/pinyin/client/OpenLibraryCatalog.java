package org.fr.pinyin.client;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.fr.pinyin.domain.CatalogEdition;
import org.fr.pinyin.domain.CoverImage;
import org.fr.pinyin.domain.Isbn;
import org.fr.pinyin.exception.CatalogUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Open Library: covers and missing authors for an ISBN, and the search by title. */
@Component
class OpenLibraryCatalog implements CatalogComplement, TitleCatalog {

    private static final int RESULTS_ASKED = 20;
    private static final int RESULTS_KEPT = 5;
    private static final String SEARCH_FIELDS =
            "key,author_name,editions,editions.key,editions.title,editions.isbn,editions.publisher,editions.cover_i";
    /** Characters that the search would read as commands instead of text. */
    private static final Pattern SEARCH_SYNTAX = Pattern.compile("[+\\-&|!(){}\\[\\]^\"~*?:\\\\/]");
    private static final Logger LOG = LoggerFactory.getLogger(OpenLibraryCatalog.class);

    private final RestClient search;
    private final RestClient covers;

    OpenLibraryCatalog(@Value("${pinyin.catalog.open-library-url}") String searchUrl,
            @Value("${pinyin.catalog.open-library-covers-url}") String coversUrl) {
        this.search = CatalogHttp.client(searchUrl);
        this.covers = CatalogHttp.client(coversUrl);
    }

    @Override
    public List<CatalogMatch> searchByTitle(String title) {
        try {
            Result result = search.get()
                    .uri("/search.json?q={query}&lang=pt&limit={limit}&fields={fields}",
                            asText(title), RESULTS_ASKED, SEARCH_FIELDS)
                    .retrieve()
                    .body(Result.class);
            return onePerIsbn(documentsOf(result).stream().map(this::toMatch).flatMap(Optional::stream))
                    .limit(RESULTS_KEPT)
                    .toList();
        } catch (RestClientException failure) {
            throw new CatalogUnavailableException(failure);
        }
    }

    @Override
    public List<String> authorsOf(Isbn isbn) {
        try {
            Result result = search.get()
                    .uri("/search.json?isbn={isbn}&fields=author_name&limit=1", isbn.value())
                    .retrieve()
                    .body(Result.class);
            return documentsOf(result).stream().findFirst().map(this::authorsIn).orElseGet(List::of);
        } catch (RestClientException failure) {
            LOG.warn("Não foi possível consultar os autores na Open Library", failure);
            return List.of();
        }
    }

    @Override
    public Optional<CoverImage> coverOf(Isbn isbn) {
        return download("/b/isbn/{key}-L.jpg?default=false", isbn.value());
    }

    @Override
    public Optional<CoverImage> coverOf(CatalogMatch match) {
        return match.coverNumber() == null
                ? Optional.empty()
                : download("/b/id/{key}-L.jpg?default=false", match.coverNumber());
    }

    @Override
    public String name() {
        return "Open Library";
    }

    /** "default=false" asks for a 404, instead of a blank picture, when there is no cover. */
    private Optional<CoverImage> download(String path, Object key) {
        try {
            return covers.get()
                    .uri(path, key)
                    .exchange((request, response) -> response.getStatusCode().is2xxSuccessful()
                            ? read(response.getBody())
                            : Optional.<CoverImage>empty());
        } catch (RestClientException failure) {
            LOG.warn("Não foi possível baixar a capa da Open Library", failure);
            return Optional.empty();
        }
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

    /** The same edition may appear under more than one work: the best placed one stays. */
    private Stream<CatalogMatch> onePerIsbn(Stream<CatalogMatch> matches) {
        return matches
                .collect(Collectors.toMap(match -> match.edition().isbn(), Function.identity(),
                        (first, repeated) -> first, LinkedHashMap::new))
                .values()
                .stream();
    }

    private static String asText(String title) {
        return SEARCH_SYNTAX.matcher(title).replaceAll(" ").toLowerCase(Locale.ROOT).strip();
    }

    private List<Document> documentsOf(Result result) {
        return result == null || result.docs() == null ? List.of() : result.docs();
    }

    /** Only Brazilian editions count: the rest is mostly unrelated to what was searched. */
    private Optional<CatalogMatch> toMatch(Document work) {
        if (work.editions() == null || work.editions().docs() == null) {
            return Optional.empty();
        }
        return work.editions().docs().stream()
                .filter(edition -> edition.title() != null && !edition.title().isBlank())
                .findFirst()
                .flatMap(edition -> brazilianIsbn(edition).map(isbn -> new CatalogMatch(
                        new CatalogEdition(isbn, edition.title().strip(), authorsIn(work), publisherOf(edition)),
                        edition.cover_i())));
    }

    private Optional<Isbn> brazilianIsbn(Edition edition) {
        if (edition.isbn() == null) {
            return Optional.empty();
        }
        return edition.isbn().stream()
                .filter(Objects::nonNull)
                .filter(Isbn::isValid)
                .map(Isbn::new)
                .filter(Isbn::isBrazilian)
                .max((first, second) -> Integer.compare(first.value().length(), second.value().length()));
    }

    private String publisherOf(Edition edition) {
        if (edition.publisher() == null) {
            return null;
        }
        return edition.publisher().stream()
                .filter(name -> name != null && !name.isBlank())
                .map(String::strip)
                .findFirst()
                .orElse(null);
    }

    private List<String> authorsIn(Document work) {
        if (work.author_name() == null) {
            return List.of();
        }
        // Open Library writes "[author not identified]" when it does not know
        return work.author_name().stream()
                .filter(Objects::nonNull)
                .map(String::strip)
                .filter(name -> !name.isEmpty() && !name.startsWith("["))
                .toList();
    }

    private record Result(List<Document> docs) {
    }

    private record Document(List<String> author_name, Editions editions) {
    }

    private record Editions(List<Edition> docs) {
    }

    private record Edition(String title, List<String> isbn, List<String> publisher, Long cover_i) {
    }
}
