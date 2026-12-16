package org.fr.pinyin.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.fr.pinyin.IntegrationTest;
import org.fr.pinyin.dto.CopyRequest;
import org.fr.pinyin.service.CopyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureMockMvc
@Transactional
class CollectionControllerTest extends IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CopyService copies;

    @Autowired
    private EntityManager entityManager;

    private Integer dune;
    private Integer hobbit;
    private Integer favorites;

    @BeforeEach
    void prepareLibrary() throws Exception {
        dune = register("Duna", "Frank Herbert", null);
        hobbit = register("O Hobbit", "J. R. R. Tolkien", null);
        favorites = create("Favoritos");
    }

    @Test
    void createsAnEmptyCollection() throws Exception {
        send(post("/collections"), "{\"name\": \" Terror \", \"description\": \" \"}")
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Terror"))
                .andExpect(jsonPath("$.description").doesNotExist())
                .andExpect(jsonPath("$.copyCount").value(0))
                .andExpect(jsonPath("$.preview", empty()));
    }

    @Test
    void requiresANameThatIsNotTaken() throws Exception {
        send(post("/collections"), "{\"name\": \" \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("name"));
        send(post("/collections"), "{\"name\": \"FAVORÍTOS\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].message").value("Já existe uma coleção com esse nome."));
    }

    @Test
    void renamesKeepingTheCopies() throws Exception {
        add(favorites, dune);

        send(put("/collections/" + favorites), "{\"name\": \"favoritos\", \"description\": \"Os melhores\"}")
                .andExpect(jsonPath("$.name").value("favoritos"))
                .andExpect(jsonPath("$.description").value("Os melhores"))
                .andExpect(jsonPath("$.copyCount").value(1));

        create("Terror");
        send(put("/collections/" + favorites), "{\"name\": \"terror\"}").andExpect(status().isBadRequest());
    }

    @Test
    void searchesAndSortsByName() throws Exception {
        create("Ficção");
        create("Terror");

        mockMvc.perform(get("/collections"))
                .andExpect(jsonPath("$.items[*].name", contains("Favoritos", "Ficção", "Terror")));
        mockMvc.perform(get("/collections").param("sort", "NAME_DESC"))
                .andExpect(jsonPath("$.items[0].name").value("Terror"));
        mockMvc.perform(get("/collections").param("query", "ficcao"))
                .andExpect(jsonPath("$.items[*].name", contains("Ficção")));
    }

    @Test
    void listsOnePageAtATimeOrOnlyTheAskedOnes() throws Exception {
        Integer horror = create("Terror");
        create("Ficção");

        mockMvc.perform(get("/collections").param("size", "2").param("page", "1"))
                .andExpect(jsonPath("$.items[*].name", contains("Terror")))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
        mockMvc.perform(get("/collections").param("ids", String.valueOf(horror), String.valueOf(favorites)))
                .andExpect(jsonPath("$.items[*].name", contains("Favoritos", "Terror")));
        mockMvc.perform(get("/collections").param("size", "101")).andExpect(status().isBadRequest());
    }

    @Test
    void doesNotRepeatACopyAndTakesItOutOnlyOfTheCollection() throws Exception {
        add(favorites, dune, hobbit);
        add(favorites, dune).andExpect(jsonPath("$.copyCount").value(2))
                .andExpect(jsonPath("$.preview[*].title", contains("O Hobbit", "Duna")));

        send(post("/collections/" + favorites + "/copies/removal"), copyIds(dune))
                .andExpect(jsonPath("$.copyCount").value(1));
        mockMvc.perform(get("/copies/" + dune)).andExpect(jsonPath("$.collections", empty()));
    }

    @Test
    void listsTheCopiesOfACollectionWithTheirSituation() throws Exception {
        add(favorites, dune);
        send(post("/copies/" + dune + "/loan"), "{\"recipient\": \"Ana\", \"lentOn\": \"2026-01-10\"}");

        mockMvc.perform(get("/copies").param("collectionId", favorites.toString()))
                .andExpect(jsonPath("$.items[*].title", contains("Duna")))
                .andExpect(jsonPath("$.items[0].lent").value(true))
                .andExpect(jsonPath("$.items[0].collections[*].name", contains("Favoritos")));
        mockMvc.perform(get("/copies").param("excludedCollectionId", favorites.toString()))
                .andExpect(jsonPath("$.items[*].title", contains("O Hobbit")))
                .andExpect(jsonPath("$.items[0].lent").value(false));
    }

    @Test
    void filtersByLoanSituationAlone_andTogetherWithTheCollection() throws Exception {
        add(favorites, dune);
        send(post("/copies/" + dune + "/loan"), "{\"recipient\": \"Ana\", \"lentOn\": \"2026-01-10\"}");

        mockMvc.perform(get("/copies").param("lent", "true"))
                .andExpect(jsonPath("$.items[*].title", contains("Duna")))
                .andExpect(jsonPath("$.totalElements").value(1));
        mockMvc.perform(get("/copies").param("lent", "false"))
                .andExpect(jsonPath("$.items[*].title", contains("O Hobbit")));
        mockMvc.perform(get("/copies").param("lent", "false").param("collectionId", favorites.toString()))
                .andExpect(jsonPath("$.items", empty()));
        mockMvc.perform(get("/copies").param("lent", "true").param("collectionId", favorites.toString()))
                .andExpect(jsonPath("$.items[*].title", contains("Duna")));
        mockMvc.perform(get("/copies"))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void searchesByAuthorOnlyWhenAsked() throws Exception {
        mockMvc.perform(get("/copies").param("query", "tolkien"))
                .andExpect(jsonPath("$.items", empty()));
        mockMvc.perform(get("/copies").param("query", "tolkien").param("searchAuthors", "true"))
                .andExpect(jsonPath("$.items[*].title", contains("O Hobbit")));
    }

    @Test
    void hidesTheCopiesThatLeftTheLibraryUntilTheyReturn() throws Exception {
        add(favorites, dune);
        send(post("/copies/" + dune + "/removal"), "{\"removedOn\": \"2026-01-10\"}");

        mockMvc.perform(get("/collections/" + favorites)).andExpect(jsonPath("$.copyCount").value(0));
        add(favorites, dune).andExpect(status().isConflict());

        mockMvc.perform(delete("/copies/" + dune + "/removal"));
        mockMvc.perform(get("/collections/" + favorites)).andExpect(jsonPath("$.copyCount").value(1));
    }

    @Test
    void choosesTheCollectionsOfACopy() throws Exception {
        Integer horror = create("Terror");
        Integer dracula = register("Drácula", "Bram Stoker", List.of(favorites, horror));
        mockMvc.perform(get("/copies/" + dracula))
                .andExpect(jsonPath("$.collections[*].name", contains("Favoritos", "Terror")));

        send(put("/copies/" + dracula), "{\"title\": \"Drácula\"}")
                .andExpect(jsonPath("$.collections", hasSize(2)));
        send(put("/copies/" + dracula), "{\"title\": \"Drácula\", \"collectionIds\": [" + horror + "]}")
                .andExpect(jsonPath("$.collections[*].name", contains("Terror")));
        send(put("/copies/" + dracula), "{\"title\": \"Drácula\", \"collectionIds\": []}")
                .andExpect(jsonPath("$.collections", empty()));
        send(put("/copies/" + dracula), "{\"title\": \"Drácula\", \"collectionIds\": [999]}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("collectionIds"));
    }

    @Test
    void deletesOnlyTheCollection() throws Exception {
        add(favorites, dune);
        entityManager.flush();

        mockMvc.perform(delete("/collections/" + favorites)).andExpect(status().isNoContent());
        entityManager.flush();

        mockMvc.perform(get("/collections/" + favorites)).andExpect(status().isNotFound());
        mockMvc.perform(get("/copies/" + dune)).andExpect(status().isOk())
                .andExpect(jsonPath("$.collections", empty()));
    }

    @Test
    void startsTheManualOrderAsOnTheShelfAndKeepsWhatTheUserMoves() throws Exception {
        Integer emma = register("Emma", "Jane Austen", null);
        add(favorites, hobbit, emma, dune);
        entityManager.flush();
        assertManualOrder("Duna", "Emma", "O Hobbit");

        move(favorites, hobbit, 0).andExpect(status().isNoContent());
        entityManager.flush();
        assertManualOrder("O Hobbit", "Duna", "Emma");

        Integer akira = register("Akira", "Otomo", null);
        add(favorites, akira);
        entityManager.flush();
        assertManualOrder("O Hobbit", "Duna", "Emma", "Akira");

        move(favorites, hobbit, 99).andExpect(status().isNoContent());
        entityManager.flush();
        assertManualOrder("Duna", "Emma", "Akira", "O Hobbit");
    }

    @Test
    void refusesAManualOrderWithoutCollectionAndAMoveOfACopyThatIsOutOfIt() throws Exception {
        add(favorites, dune);
        entityManager.flush();

        mockMvc.perform(get("/copies").param("sort", "MANUAL"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("sort"));
        move(favorites, hobbit, 0).andExpect(status().isBadRequest());
        move(favorites, dune, -1).andExpect(status().isBadRequest());
        move(999, dune, 0).andExpect(status().isNotFound());
    }

    private ResultActions move(Integer collectionId, Integer copyId, int position) throws Exception {
        return send(put("/collections/" + collectionId + "/copies/" + copyId + "/position"),
                "{\"position\": " + position + "}");
    }

    private void assertManualOrder(String... titles) throws Exception {
        mockMvc.perform(get("/copies").param("sort", "MANUAL").param("collectionId", favorites.toString()))
                .andExpect(jsonPath("$.items[*].title", contains(titles)))
                .andExpect(jsonPath("$.totalElements").value(titles.length));
    }

    @Test
    void refusesWhatDoesNotExist() throws Exception {
        add(999, dune).andExpect(status().isNotFound());
        add(favorites, 999).andExpect(status().isNotFound());
        send(post("/collections/" + favorites + "/copies"), "{\"copyIds\": []}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("copyIds"));
    }

    @Test
    void requiresTheToken() throws Exception {
        mockMvc.perform(get("/collections").header(HttpHeaders.AUTHORIZATION, ""))
                .andExpect(status().isUnauthorized());
    }

    private Integer register(String title, String author, List<Integer> collectionIds) {
        return copies.register(new CopyRequest(title, null, List.of(author), null, null, null, null, null,
                null, null, null, collectionIds, null, null, null)).id();
    }

    private Integer create(String name) throws Exception {
        String body = send(post("/collections"), "{\"name\": \"" + name + "\"}")
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions add(Integer collectionId, Integer... ids) throws Exception {
        return send(post("/collections/" + collectionId + "/copies"), copyIds(ids));
    }

    private String copyIds(Integer... ids) {
        return Arrays.stream(ids).map(String::valueOf).collect(Collectors.joining(",", "{\"copyIds\": [", "]}"));
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
