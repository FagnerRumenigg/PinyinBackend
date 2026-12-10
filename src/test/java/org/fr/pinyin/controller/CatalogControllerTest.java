package org.fr.pinyin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.fr.pinyin.ImageFixtures;
import org.fr.pinyin.IntegrationTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** The catalogs are played by a local server: the tests never go to the internet. */
@AutoConfigureMockMvc
class CatalogControllerTest extends IntegrationTest {

    private static final String ISBN = "9788581050485";
    private static final String BOOK_PATH = "/api/isbn/v1/" + ISBN;
    private static final String SEARCH_PATH = "/search.json";
    private static final String COVER_PATH = "/b/isbn/" + ISBN + "-L.jpg";
    private static final Answer NOTHING = new Answer(404, new byte[0]);

    private static final Map<String, Answer> ANSWERS = new ConcurrentHashMap<>();
    private static final List<String> REQUESTS = new CopyOnWriteArrayList<>();
    private static final HttpServer SERVER = startCatalog();

    @Autowired
    private MockMvc mockMvc;

    private record Answer(int status, byte[] body) {
    }

    @DynamicPropertySource
    static void useLocalCatalog(DynamicPropertyRegistry registry) {
        String url = "http://127.0.0.1:" + SERVER.getAddress().getPort();
        registry.add("pinyin.catalog.brasil-api-url", () -> url);
        registry.add("pinyin.catalog.open-library-url", () -> url);
        registry.add("pinyin.catalog.open-library-covers-url", () -> url);
    }

    @AfterAll
    static void stopCatalog() {
        SERVER.stop(0);
    }

    @BeforeEach
    void forgetAnswers() {
        ANSWERS.clear();
        REQUESTS.clear();
    }

    @Test
    void describesTheEditionWithItsCover() throws Exception {
        answer(BOOK_PATH, """
                {"isbn": "9788581050485", "title": "O iluminado ", "authors": ["Stephen King"],
                 "publisher": "Suma das Letras ", "cover_url": null, "page_count": 464}
                """);
        ANSWERS.put(COVER_PATH, new Answer(200, ImageFixtures.jpeg()));

        mockMvc.perform(get("/catalog/isbn/978-85-8105-048-5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value(ISBN))
                .andExpect(jsonPath("$.title").value("O iluminado"))
                .andExpect(jsonPath("$.authors[0]").value("Stephen King"))
                .andExpect(jsonPath("$.publisher").value("Suma das Letras"))
                .andExpect(jsonPath("$.cover.contentType").value("image/jpeg"))
                .andExpect(jsonPath("$.cover.data")
                        .value(Base64.getEncoder().encodeToString(ImageFixtures.jpeg())))
                .andExpect(jsonPath("$.cover.source").value("Open Library"));

        assertThat(REQUESTS).noneMatch(request -> request.startsWith(SEARCH_PATH));
    }

    @Test
    void takesTheMissingAuthorsFromTheComplement() throws Exception {
        answer(BOOK_PATH, "{\"title\": \"O iluminado\", \"authors\": []}");
        answer(SEARCH_PATH, """
                {"numFound": 1, "docs": [{"author_name": ["Stephen King", "[author not identified]"]}]}
                """);

        mockMvc.perform(get("/catalog/isbn/" + ISBN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authors.length()").value(1))
                .andExpect(jsonPath("$.authors[0]").value("Stephen King"))
                .andExpect(jsonPath("$.publisher").isEmpty())
                .andExpect(jsonPath("$.cover").isEmpty());
    }

    @Test
    void keepsTheEditionWhenTheComplementFails() throws Exception {
        answer(BOOK_PATH, "{\"title\": \"O iluminado\"}");
        ANSWERS.put(SEARCH_PATH, new Answer(500, new byte[0]));
        ANSWERS.put(COVER_PATH, new Answer(403, new byte[0]));

        mockMvc.perform(get("/catalog/isbn/" + ISBN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authors").isEmpty())
                .andExpect(jsonPath("$.cover").isEmpty());
    }

    @Test
    void ignoresACoverThatIsNotAnImage() throws Exception {
        answer(BOOK_PATH, "{\"title\": \"O iluminado\"}");
        answer(COVER_PATH, "<html>manutenção</html>");

        mockMvc.perform(get("/catalog/isbn/" + ISBN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cover").isEmpty());
    }

    @Test
    void saysWhenTheCatalogDoesNotKnowTheIsbn() throws Exception {
        mockMvc.perform(get("/catalog/isbn/" + ISBN))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("O catálogo não encontrou o ISBN " + ISBN + "."));

        ANSWERS.put(BOOK_PATH, new Answer(400, new byte[0]));
        mockMvc.perform(get("/catalog/isbn/" + ISBN)).andExpect(status().isNotFound());
    }

    @Test
    void saysWhenTheCatalogIsUnavailable() throws Exception {
        ANSWERS.put(BOOK_PATH, new Answer(500, new byte[0]));

        mockMvc.perform(get("/catalog/isbn/" + ISBN))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message")
                        .value("O catálogo está indisponível. Tente de novo ou cadastre manualmente."));
    }

    @Test
    void refusesAnInvalidIsbnWithoutConsultingTheCatalog() throws Exception {
        mockMvc.perform(get("/catalog/isbn/123"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("isbn"));

        assertThat(REQUESTS).isEmpty();
    }

    @Test
    void searchesBrazilianEditionsByTitle() throws Exception {
        answer(SEARCH_PATH, """
                {"numFound": 4, "docs": [
                  {"author_name": ["Rick Riordan"], "editions": {"docs": [
                    {"title": "O ladrão de raios", "publisher": ["Intrínseca"], "cover_i": 7,
                     "isbn": ["8598078697", "9788598078694"]}]}},
                  {"editions": {"docs": [
                    {"title": "The Lightning Thief", "isbn": ["9780786838653"]}]}},
                  {"editions": {"docs": [{"title": "Sem ISBN"}]}},
                  {"editions": {"docs": [{"title": "Repetido", "isbn": ["9788598078694"]}]}},
                  {"author_name": ["[author not identified]"], "editions": {"docs": [
                    {"title": "O mar de monstros", "isbn": ["9788580575408"]}]}}
                ]}
                """);
        ANSWERS.put("/b/id/7-L.jpg", new Answer(200, ImageFixtures.jpeg()));

        mockMvc.perform(get("/catalog/search").param("title", "O ladrão: de raios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].isbn").value("9788598078694"))
                .andExpect(jsonPath("$[0].title").value("O ladrão de raios"))
                .andExpect(jsonPath("$[0].authors[0]").value("Rick Riordan"))
                .andExpect(jsonPath("$[0].publisher").value("Intrínseca"))
                .andExpect(jsonPath("$[0].cover.source").value("Open Library"))
                .andExpect(jsonPath("$[1].title").value("O mar de monstros"))
                .andExpect(jsonPath("$[1].authors").isEmpty())
                .andExpect(jsonPath("$[1].cover").isEmpty());
    }

    @Test
    void answersAnEmptyListWhenNoTitleMatches() throws Exception {
        answer(SEARCH_PATH, "{\"numFound\": 0, \"docs\": []}");

        mockMvc.perform(get("/catalog/search").param("title", "nada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void saysWhenTheTitleSearchIsUnavailable() throws Exception {
        ANSWERS.put(SEARCH_PATH, new Answer(500, new byte[0]));

        mockMvc.perform(get("/catalog/search").param("title", "Duna")).andExpect(status().isServiceUnavailable());
    }

    @Test
    void requiresATitleToSearch() throws Exception {
        mockMvc.perform(get("/catalog/search").param("title", "  "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("title"));

        assertThat(REQUESTS).isEmpty();
    }

    private static void answer(String path, String body) {
        ANSWERS.put(path, new Answer(200, body.getBytes(StandardCharsets.UTF_8)));
    }

    private static HttpServer startCatalog() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/", exchange -> {
                String path = exchange.getRequestURI().getPath();
                REQUESTS.add(path);
                Answer answer = ANSWERS.getOrDefault(path, NOTHING);
                exchange.getResponseHeaders().add("Content-Type",
                        path.startsWith("/b/") ? "image/jpeg" : "application/json");
                exchange.sendResponseHeaders(answer.status(), answer.body().length == 0 ? -1 : answer.body().length);
                exchange.getResponseBody().write(answer.body());
                exchange.close();
            });
            server.start();
            return server;
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }
}
