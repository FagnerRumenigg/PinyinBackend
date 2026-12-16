package org.fr.pinyin.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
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
class ShelfControllerTest extends IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CopyService copies;

    @Autowired
    private EntityManager entityManager;

    private Integer dune;
    private Integer hobbit;
    private Integer livingRoom;

    @BeforeEach
    void prepareLibrary() throws Exception {
        dune = register("Duna");
        hobbit = register("O Hobbit");
        livingRoom = create("Sala");
    }

    @Test
    void createsAShelfWithOneLevel() throws Exception {
        send(post("/shelves"), "{\"name\": \" Quarto \"}")
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Quarto"))
                .andExpect(jsonPath("$.rows", hasSize(1)))
                .andExpect(jsonPath("$.rows[0].position").value(1))
                .andExpect(jsonPath("$.rows[0].copies", empty()));
    }

    @Test
    void requiresANameThatIsNotTaken() throws Exception {
        send(post("/shelves"), "{\"name\": \" \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("name"));
        send(post("/shelves"), "{\"name\": \"SALA\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].message").value("Já existe uma estante com esse nome."));
    }

    @Test
    void renamesKeepingTheCopies() throws Exception {
        place(livingRoom, rowOf(livingRoom, 0), dune);

        send(put("/shelves/" + livingRoom), "{\"name\": \"Escritório\"}")
                .andExpect(jsonPath("$.name").value("Escritório"))
                .andExpect(jsonPath("$.rows[0].copies[*].title", contains("Duna")));

        create("Quarto");
        send(put("/shelves/" + livingRoom), "{\"name\": \"quarto\"}").andExpect(status().isBadRequest());
    }

    @Test
    void listsTheShelvesWithTheirLevelsAndCopies() throws Exception {
        create("Quarto");
        place(livingRoom, rowOf(livingRoom, 0), dune, hobbit);
        send(post("/shelves/" + livingRoom + "/rows"), "{}");

        mockMvc.perform(get("/shelves"))
                .andExpect(jsonPath("$.items[*].name", contains("Quarto", "Sala")))
                .andExpect(jsonPath("$.items[1].rowCount").value(2))
                .andExpect(jsonPath("$.items[1].copyCount").value(2))
                .andExpect(jsonPath("$.items[0].copyCount").value(0));
        mockMvc.perform(get("/shelves").param("size", "1").param("page", "1"))
                .andExpect(jsonPath("$.items[*].name", contains("Sala")))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void addsLevelsOnTop_andRemovesOnesKeepingTheNumbersInARow() throws Exception {
        mockMvc.perform(post("/shelves/" + livingRoom + "/rows")).andExpect(status().isCreated());
        mockMvc.perform(post("/shelves/" + livingRoom + "/rows"))
                .andExpect(jsonPath("$.rows[*].position", contains(1, 2, 3)));
        Integer first = rowOf(livingRoom, 0);
        place(livingRoom, rowOf(livingRoom, 1), dune);

        mockMvc.perform(delete("/shelves/" + livingRoom + "/rows/" + first))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rows[*].position", contains(1, 2)))
                .andExpect(jsonPath("$.rows[0].copies[*].title", contains("Duna")));
    }

    @Test
    void namesALevelAndTakesTheNameAway() throws Exception {
        String row = "/shelves/" + livingRoom + "/rows/" + rowOf(livingRoom, 0);

        send(put(row), "{\"name\": \" Mangás \"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rows[0].name").value("Mangás"));
        send(put(row), "{\"name\": \" \"}").andExpect(jsonPath("$.rows[0].name").value(nullValue()));
    }

    @Test
    void refusesATooLongNameAndALevelOfAnotherShelf() throws Exception {
        Integer bedroom = create("Quarto");

        send(put("/shelves/" + livingRoom + "/rows/" + rowOf(livingRoom, 0)), "{\"name\": \"" + "a".repeat(61) + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("name"));
        send(put("/shelves/" + livingRoom + "/rows/" + rowOf(bedroom, 0)), "{\"name\": \"HQs\"}")
                .andExpect(status().isNotFound());
    }

    @Test
    void keepsAtLeastOneLevel() throws Exception {
        mockMvc.perform(delete("/shelves/" + livingRoom + "/rows/" + rowOf(livingRoom, 0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("rows"));
    }

    @Test
    void leavesWithoutAShelfTheCopiesOfARemovedLevel() throws Exception {
        Integer second = addRow(livingRoom);
        place(livingRoom, second, dune);

        mockMvc.perform(delete("/shelves/" + livingRoom + "/rows/" + second)).andExpect(status().isOk());
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/copies").param("unplaced", "true"))
                .andExpect(jsonPath("$.items[*].title", contains("Duna", "O Hobbit")));
    }

    @Test
    void placesCopiesAtTheEndOfTheLevelAndMovesTheOnesThatWereElsewhere() throws Exception {
        Integer bedroom = create("Quarto");
        place(livingRoom, rowOf(livingRoom, 0), dune, hobbit);
        mockMvc.perform(get("/shelves/" + livingRoom))
                .andExpect(jsonPath("$.rows[0].copies[*].title", contains("Duna", "O Hobbit")));

        place(bedroom, rowOf(bedroom, 0), dune);

        mockMvc.perform(get("/shelves/" + livingRoom))
                .andExpect(jsonPath("$.rows[0].copies[*].title", contains("O Hobbit")));
        mockMvc.perform(get("/shelves/" + bedroom))
                .andExpect(jsonPath("$.rows[0].copies[*].title", contains("Duna")));
        place(livingRoom, rowOf(livingRoom, 0), dune)
                .andExpect(jsonPath("$.rows[0].copies[*].title", contains("O Hobbit", "Duna")));
    }

    @Test
    void arrangesTheCopiesOfTheShelfAcrossItsLevels() throws Exception {
        Integer first = rowOf(livingRoom, 0);
        Integer second = addRow(livingRoom);
        place(livingRoom, first, dune, hobbit);

        send(put("/shelves/" + livingRoom + "/layout"), layout(first, List.of(hobbit), second, List.of(dune)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rows[0].copies[*].title", contains("O Hobbit")))
                .andExpect(jsonPath("$.rows[1].copies[*].title", contains("Duna")));

        send(put("/shelves/" + livingRoom + "/layout"), layout(first, List.of(dune, hobbit), second, List.of()))
                .andExpect(jsonPath("$.rows[0].copies[*].title", contains("Duna", "O Hobbit")))
                .andExpect(jsonPath("$.rows[1].copies", empty()));
    }

    @Test
    void refusesALayoutThatLeavesCopiesOutOrBringsOthersIn() throws Exception {
        Integer first = rowOf(livingRoom, 0);
        place(livingRoom, first, dune);

        send(put("/shelves/" + livingRoom + "/layout"), layout(first, List.of()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("rows"));
        send(put("/shelves/" + livingRoom + "/layout"), layout(first, List.of(dune, hobbit)))
                .andExpect(status().isBadRequest());
        send(put("/shelves/" + livingRoom + "/layout"), layout(first, List.of(dune, dune)))
                .andExpect(status().isBadRequest());
        send(put("/shelves/" + livingRoom + "/layout"), layout(first + 999, List.of(dune)))
                .andExpect(status().isNotFound());
    }

    @Test
    void organizesBySeriesThenVolumeThenTitleKeepingTheSizeOfEachLevel() throws Exception {
        Integer vagabond2 = register("Vagabond 2", "Vagabond", 2);
        Integer vagabond1 = register("Vagabond 1", "Vagabond", 1);
        Integer akira = register("Akira", "Akira", 1);
        Integer first = rowOf(livingRoom, 0);
        Integer second = addRow(livingRoom);
        place(livingRoom, first, hobbit, vagabond2, dune);
        place(livingRoom, second, vagabond1, akira);

        mockMvc.perform(post("/shelves/" + livingRoom + "/organization"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rows[0].copies[*].title", contains("Akira", "Vagabond 1", "Vagabond 2")))
                .andExpect(jsonPath("$.rows[1].copies[*].title", contains("Duna", "O Hobbit")));
    }

    @Test
    void marksTheCopiesThatAreLent() throws Exception {
        place(livingRoom, rowOf(livingRoom, 0), dune, hobbit);
        send(post("/copies/" + dune + "/loan"), "{\"recipient\": \"Ana\", \"lentOn\": \"2026-01-10\"}")
                .andExpect(status().isCreated());

        mockMvc.perform(get("/shelves/" + livingRoom))
                .andExpect(jsonPath("$.rows[0].copies[*].lent", contains(true, false)));
    }

    @Test
    void keepsThePilesTheUserMade() throws Exception {
        Integer emma = register("Emma");
        Integer first = rowOf(livingRoom, 0);
        place(livingRoom, first, dune, hobbit, emma);

        send(put("/shelves/" + livingRoom + "/layout"),
                "{\"rows\": [{\"rowId\": " + first + ", \"copyIds\": [" + dune + "," + hobbit + "," + emma
                        + "], \"pileStarts\": [" + hobbit + "]}]}")
                .andExpect(jsonPath("$.rows[0].copies[*].startsPile", contains(false, true, false)));

        // Without saying anything about piles, they stay
        send(put("/shelves/" + livingRoom + "/layout"), layout(first, List.of(dune, hobbit, emma)))
                .andExpect(jsonPath("$.rows[0].copies[*].startsPile", contains(false, true, false)));

        // The pile goes on with the next copy when its first one leaves
        send(post("/shelves/" + livingRoom + "/copies/removal"), copyIds(hobbit))
                .andExpect(jsonPath("$.rows[0].copies[*].title", contains("Duna", "Emma")))
                .andExpect(jsonPath("$.rows[0].copies[*].startsPile", contains(false, true)));
    }

    @Test
    void organizingGivesEachSeriesItsOwnPile() throws Exception {
        Integer vagabond1 = register("Vagabond 1", "Vagabond", 1);
        Integer vagabond2 = register("Vagabond 2", "Vagabond", 2);
        Integer akira = register("Akira", "Akira", 1);
        place(livingRoom, rowOf(livingRoom, 0), dune, vagabond2, akira, vagabond1, hobbit);

        mockMvc.perform(post("/shelves/" + livingRoom + "/organization"))
                .andExpect(jsonPath("$.rows[0].copies[*].title",
                        contains("Akira", "Vagabond 1", "Vagabond 2", "Duna", "O Hobbit")))
                .andExpect(jsonPath("$.rows[0].copies[*].startsPile", contains(false, true, false, true, false)));
    }

    @Test
    void takesCopiesOffOnlyThisShelf() throws Exception {
        Integer bedroom = create("Quarto");
        place(livingRoom, rowOf(livingRoom, 0), dune);

        send(post("/shelves/" + bedroom + "/copies/removal"), copyIds(dune));
        mockMvc.perform(get("/shelves/" + livingRoom))
                .andExpect(jsonPath("$.rows[0].copies", hasSize(1)));

        send(post("/shelves/" + livingRoom + "/copies/removal"), copyIds(dune))
                .andExpect(jsonPath("$.rows[0].copies", empty()));
        mockMvc.perform(get("/copies").param("unplaced", "true"))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void listsOnlyTheCopiesWithoutAShelf() throws Exception {
        place(livingRoom, rowOf(livingRoom, 0), dune);

        mockMvc.perform(get("/copies").param("unplaced", "true"))
                .andExpect(jsonPath("$.items[*].title", contains("O Hobbit")));
        mockMvc.perform(get("/copies").param("unplaced", "false"))
                .andExpect(jsonPath("$.totalElements").value(2));
        mockMvc.perform(get("/copies"))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void hidesTheCopiesThatLeftTheLibraryUntilTheyReturn() throws Exception {
        place(livingRoom, rowOf(livingRoom, 0), dune);
        send(post("/copies/" + dune + "/removal"), "{\"removedOn\": \"2026-01-10\"}");

        mockMvc.perform(get("/shelves/" + livingRoom)).andExpect(jsonPath("$.rows[0].copies", empty()));
        mockMvc.perform(get("/shelves")).andExpect(jsonPath("$.items[0].copyCount").value(0));
        place(livingRoom, rowOf(livingRoom, 0), dune).andExpect(status().isConflict());

        mockMvc.perform(delete("/copies/" + dune + "/removal"));
        mockMvc.perform(get("/shelves/" + livingRoom))
                .andExpect(jsonPath("$.rows[0].copies[*].title", contains("Duna")));
    }

    @Test
    void deletesOnlyTheShelf() throws Exception {
        place(livingRoom, rowOf(livingRoom, 0), dune);
        entityManager.flush();

        mockMvc.perform(delete("/shelves/" + livingRoom)).andExpect(status().isNoContent());
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/shelves/" + livingRoom)).andExpect(status().isNotFound());
        mockMvc.perform(get("/copies/" + dune)).andExpect(status().isOk());
        mockMvc.perform(get("/copies").param("unplaced", "true"))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void refusesWhatDoesNotExist() throws Exception {
        place(999, 1, dune).andExpect(status().isNotFound());
        place(livingRoom, 999, dune).andExpect(status().isNotFound());
        place(livingRoom, rowOf(livingRoom, 0), 999).andExpect(status().isNotFound());
        mockMvc.perform(delete("/shelves/" + livingRoom + "/rows/999")).andExpect(status().isBadRequest());
        send(post("/shelves/" + livingRoom + "/rows/" + rowOf(livingRoom, 0) + "/copies"), "{\"copyIds\": []}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("copyIds"));
    }

    @Test
    void requiresTheToken() throws Exception {
        mockMvc.perform(get("/shelves").header(HttpHeaders.AUTHORIZATION, ""))
                .andExpect(status().isUnauthorized());
    }

    private Integer register(String title) {
        return copies.register(new CopyRequest(title, null, List.of("Autor"), null, null, null, null, null,
                null, null, null, null, null, null, null)).id();
    }

    private Integer register(String title, String series, int volume) {
        return copies.register(new CopyRequest(title, null, List.of("Autor"), null, null, null, null, series,
                volume, null, null, null, null, null, null)).id();
    }

    private String layout(Object... rowsAndCopies) {
        List<String> rows = new java.util.ArrayList<>();
        for (int index = 0; index < rowsAndCopies.length; index += 2) {
            @SuppressWarnings("unchecked")
            List<Integer> ids = (List<Integer>) rowsAndCopies[index + 1];
            rows.add("{\"rowId\": " + rowsAndCopies[index] + ", \"copyIds\": " + ids + "}");
        }
        return "{\"rows\": [" + String.join(",", rows) + "]}";
    }

    private Integer create(String name) throws Exception {
        String body = send(post("/shelves"), "{\"name\": \"" + name + "\"}")
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private Integer rowOf(Integer shelfId, int index) throws Exception {
        String body = mockMvc.perform(get("/shelves/" + shelfId)).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.rows[" + index + "].id");
    }

    private Integer addRow(Integer shelfId) throws Exception {
        String body = mockMvc.perform(post("/shelves/" + shelfId + "/rows"))
                .andReturn().getResponse().getContentAsString();
        List<Integer> rows = JsonPath.read(body, "$.rows[*].id");
        return rows.get(rows.size() - 1);
    }

    private ResultActions place(Integer shelfId, Integer rowId, Integer... ids) throws Exception {
        return send(post("/shelves/" + shelfId + "/rows/" + rowId + "/copies"), copyIds(ids));
    }

    private String copyIds(Integer... ids) {
        return Arrays.stream(ids).map(String::valueOf).collect(Collectors.joining(",", "{\"copyIds\": [", "]}"));
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
