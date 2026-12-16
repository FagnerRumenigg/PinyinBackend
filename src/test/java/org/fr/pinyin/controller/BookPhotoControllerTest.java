package org.fr.pinyin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sun.net.httpserver.HttpExchange;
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
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** The AI service and the catalogs are played by a local server: the tests never go to the internet. */
@AutoConfigureMockMvc
@Transactional
class BookPhotoControllerTest extends IntegrationTest {

    private static final String KEY = "chave-usada-so-nos-testes";
    private static final String ISBN = "9788581050485";
    private static final String AI_PATH = "/v1/messages";
    private static final String BOOK_PATH = "/api/isbn/v1/" + ISBN;
    private static final String SEARCH_PATH = "/search.json";
    private static final Answer NOTHING = new Answer(404, "");

    private static final Map<String, Answer> ANSWERS = new ConcurrentHashMap<>();
    private static final List<Received> REQUESTS = new CopyOnWriteArrayList<>();
    private static final HttpServer SERVER = startServer();

    @Autowired
    private MockMvc mockMvc;

    private record Answer(int status, String body) {
    }

    private record Received(String path, String apiKey, String body) {
    }

    @DynamicPropertySource
    static void useLocalServer(DynamicPropertyRegistry registry) {
        String url = "http://127.0.0.1:" + SERVER.getAddress().getPort();
        registry.add("pinyin.ai.url", () -> url);
        registry.add("pinyin.catalog.brasil-api-url", () -> url);
        registry.add("pinyin.catalog.open-library-url", () -> url);
        registry.add("pinyin.catalog.open-library-covers-url", () -> url);
    }

    @AfterAll
    static void stopServer() {
        SERVER.stop(0);
    }

    @BeforeEach
    void forgetAnswers() {
        ANSWERS.clear();
        REQUESTS.clear();
    }

    @Test
    void readsThePhotoAndFindsTheEditionByIsbn() throws Exception {
        saveKey();
        claudeReads("""
                {"title": " O iluminado ", "authors": ["Stephen King"], "publisher": "Suma", "isbn": "978-85-8105-048-5", "volume": ""}""");
        ANSWERS.put(BOOK_PATH, new Answer(200, """
                {"isbn": "9788581050485", "title": "O iluminado", "authors": ["Stephen King"],
                 "publisher": "Suma das Letras", "cover_url": null}"""));

        mockMvc.perform(photo())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("O iluminado"))
                .andExpect(jsonPath("$.authors[0]").value("Stephen King"))
                .andExpect(jsonPath("$.isbn").value(ISBN))
                .andExpect(jsonPath("$.volume").doesNotExist())
                .andExpect(jsonPath("$.editions.length()").value(1))
                .andExpect(jsonPath("$.editions[0].publisher").value("Suma das Letras"));
        assertThat(REQUESTS).extracting(Received::path).doesNotContain(SEARCH_PATH);
    }

    @Test
    void sendsThePhotoWithTheKeyOfTheUser() throws Exception {
        saveKey();
        claudeReads("""
                {"title": "Dragon Ball", "authors": [], "publisher": "", "isbn": "", "volume": "3"}""");

        mockMvc.perform(photo()).andExpect(status().isOk()).andExpect(jsonPath("$.volume").value(3));

        Received sent = REQUESTS.stream().filter(request -> request.path().equals(AI_PATH)).findFirst().orElseThrow();
        assertThat(sent.apiKey()).isEqualTo(KEY);
        assertThat(sent.body())
                .contains(Base64.getEncoder().encodeToString(ImageFixtures.jpeg()))
                .contains("\"media_type\":\"image/jpeg\"")
                .contains("claude-haiku-5-5")
                .contains("json_schema");
    }

    @Test
    void searchesByTitleWhenThereIsNoIsbn() throws Exception {
        saveKey();
        claudeReads("""
                {"title": "O iluminado", "authors": ["Stephen King"], "publisher": "", "isbn": "", "volume": ""}""");
        ANSWERS.put(SEARCH_PATH, new Answer(200, """
                {"docs": [{"author_name": ["Stephen King"], "editions": {"docs": [
                  {"title": "O iluminado", "isbn": ["9788581050485"], "publisher": ["Suma"]}]}}]}"""));

        mockMvc.perform(photo())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").doesNotExist())
                .andExpect(jsonPath("$.editions[0].isbn").value(ISBN));
    }

    @Test
    void searchesByTitleWhenTheCatalogDoesNotKnowTheIsbn() throws Exception {
        saveKey();
        claudeReads("""
                {"title": "O iluminado", "authors": [], "publisher": "", "isbn": "9788581050485", "volume": ""}""");
        ANSWERS.put(SEARCH_PATH, new Answer(200, """
                {"docs": [{"author_name": ["Stephen King"], "editions": {"docs": [
                  {"title": "O iluminado", "isbn": ["9788581050485"]}]}}]}"""));

        mockMvc.perform(photo())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.editions[0].title").value("O iluminado"));
    }

    @Test
    void stillReturnsWhatWasReadWhenTheCatalogIsDown() throws Exception {
        saveKey();
        claudeReads("""
                {"title": "O iluminado", "authors": [], "publisher": "", "isbn": "", "volume": ""}""");
        ANSWERS.put(SEARCH_PATH, new Answer(500, ""));

        mockMvc.perform(photo())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("O iluminado"))
                .andExpect(jsonPath("$.editions.length()").value(0));
    }

    @Test
    void asksForTheKeyBeforeReading() throws Exception {
        mockMvc.perform(photo())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Cadastre a chave da IA nas Configurações para o programa ler a foto."));
        assertThat(REQUESTS).isEmpty();
    }

    @Test
    void tellsWhenTheServiceRefusesTheKey() throws Exception {
        saveKey();
        ANSWERS.put(AI_PATH, new Answer(401, """
                {"type": "error", "error": {"type": "authentication_error", "message": "invalid x-api-key"}}"""));

        mockMvc.perform(photo())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("O serviço de IA recusou a chave. Confira a chave nas Configurações."));
    }

    @Test
    void tellsWhenTheServiceIsDown() throws Exception {
        saveKey();
        ANSWERS.put(AI_PATH, new Answer(529, "{}"));

        mockMvc.perform(photo()).andExpect(status().isServiceUnavailable());
    }

    @Test
    void tellsWhenNothingWasRead() throws Exception {
        saveKey();
        claudeReads("""
                {"title": "", "authors": [], "publisher": "", "isbn": "", "volume": ""}""");

        mockMvc.perform(photo()).andExpect(status().isUnprocessableContent());
    }

    @Test
    void tellsWhenTheServiceDeclines() throws Exception {
        saveKey();
        ANSWERS.put(AI_PATH, new Answer(200, """
                {"stop_reason": "refusal", "content": []}"""));

        mockMvc.perform(photo()).andExpect(status().isUnprocessableContent());
    }

    @Test
    void tellsWhenTheAnswerIsNotWhatWasAsked() throws Exception {
        saveKey();
        ANSWERS.put(AI_PATH, new Answer(200, """
                {"stop_reason": "end_turn", "content": [{"type": "text", "text": "não sei"}]}"""));

        mockMvc.perform(photo()).andExpect(status().isUnprocessableContent());
    }

    @Test
    void looksUpWhatWasReadElsewhereWithoutAnyKey() throws Exception {
        ANSWERS.put(BOOK_PATH, new Answer(200, """
                {"isbn": "9788581050485", "title": "O iluminado", "authors": ["Stephen King"],
                 "publisher": "Suma das Letras", "cover_url": null}"""));

        mockMvc.perform(reading("""
                        {"title": " O iluminado ", "authors": ["Stephen King"], "isbn": "978-85-8105-048-5", "volume": 2}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("O iluminado"))
                .andExpect(jsonPath("$.isbn").value(ISBN))
                .andExpect(jsonPath("$.volume").value(2))
                .andExpect(jsonPath("$.editions[0].publisher").value("Suma das Letras"));
        assertThat(REQUESTS).extracting(Received::path).doesNotContain(AI_PATH);
    }

    @Test
    void looksUpWhatWasReadByTitleAndDropsWhatIsNotAnIsbn() throws Exception {
        ANSWERS.put(SEARCH_PATH, new Answer(200, """
                {"docs": [{"author_name": ["Stephen King"], "editions": {"docs": [
                  {"title": "O iluminado", "isbn": ["9788581050485"]}]}}]}"""));

        mockMvc.perform(reading("""
                        {"title": "O iluminado", "isbn": "não sei", "volume": -3}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").doesNotExist())
                .andExpect(jsonPath("$.volume").doesNotExist())
                .andExpect(jsonPath("$.editions[0].isbn").value(ISBN));
    }

    @Test
    void refusesAReadingWithNothingInIt() throws Exception {
        mockMvc.perform(reading("""
                        {"title": "  ", "authors": [], "publisher": "", "isbn": ""}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("title"));
    }

    @Test
    void refusesAReadingWithTooLongATitle() throws Exception {
        mockMvc.perform(reading("{\"title\": \"" + "a".repeat(201) + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("title"));
    }

    @Test
    void refusesWhatIsNotAnImage() throws Exception {
        saveKey();

        mockMvc.perform(post("/catalog/image").contentType(MediaType.IMAGE_JPEG).content(new byte[] {1, 2, 3}))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("photo"));
        assertThat(REQUESTS).isEmpty();
    }

    @Test
    void refusesAnImageOverTheLimit() throws Exception {
        saveKey();
        byte[] large = new byte[5 * 1024 * 1024 + 1];
        System.arraycopy(ImageFixtures.jpeg(), 0, large, 0, ImageFixtures.jpeg().length);

        mockMvc.perform(post("/catalog/image").contentType(MediaType.IMAGE_JPEG).content(large))
                .andExpect(status().isBadRequest());
        assertThat(REQUESTS).isEmpty();
    }

    @Test
    void refusesAnotherTypeOfContent() throws Exception {
        mockMvc.perform(post("/catalog/image").contentType(MediaType.TEXT_PLAIN).content("texto"))
                .andExpect(status().isUnsupportedMediaType());
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder reading(String json) {
        return post("/catalog/reading").contentType(MediaType.APPLICATION_JSON).content(json);
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder photo() {
        return post("/catalog/image").contentType(MediaType.IMAGE_JPEG).content(ImageFixtures.jpeg());
    }

    private void saveKey() throws Exception {
        mockMvc.perform(put("/settings/ai-key").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"apiKey\": \"" + KEY + "\"}"))
                .andExpect(status().isOk());
    }

    /** The service answers with the JSON as text, like it does when asked for a format. */
    private static void claudeReads(String reading) {
        String text = reading.strip().replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
        ANSWERS.put(AI_PATH, new Answer(200,
                "{\"stop_reason\": \"end_turn\", \"content\": [{\"type\": \"text\", \"text\": \"" + text + "\"}]}"));
    }

    private static HttpServer startServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/", BookPhotoControllerTest::answer);
            server.start();
            return server;
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    private static void answer(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        REQUESTS.add(new Received(path, exchange.getRequestHeaders().getFirst("x-api-key"), body));
        Answer answer = ANSWERS.getOrDefault(path, NOTHING);
        byte[] content = answer.body().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(answer.status(), content.length == 0 ? -1 : content.length);
        exchange.getResponseBody().write(content);
        exchange.close();
    }
}
