package org.fr.pinyin.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.fr.pinyin.IntegrationTest;
import org.fr.pinyin.dto.CopyRequest;
import org.fr.pinyin.service.CopyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

/** Series, authors and people: what is done to a name is done everywhere it is written. */
@AutoConfigureMockMvc
@Transactional
class RegistryControllerTest extends IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CopyService copies;

    private int first;
    private int second;
    private int other;

    @BeforeEach
    void registerCopies() {
        first = register("Vinland", "Vinland", 1, "Panini", "Makoto Yukimura");
        second = register("Vinland: edição especial", "vinland", 2, "Devir", "makoto yukimura");
        other = register("Monster", "Monster", 1, "Panini", "Naoki Urasawa");
    }

    @Test
    void listsEachSeriesOnceAsItsLastVolume() throws Exception {
        mockMvc.perform(get("/series/registry"))
                .andExpect(jsonPath("$.items[*].name", contains("Monster", "vinland")))
                .andExpect(jsonPath("$.items[1].volumes").value(2))
                .andExpect(jsonPath("$.items[1].publisher").value("Devir"))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void pagesAndSearchesTheListings() throws Exception {
        mockMvc.perform(get("/series/registry").param("size", "1").param("page", "1"))
                .andExpect(jsonPath("$.items[*].name", contains("vinland")))
                .andExpect(jsonPath("$.totalPages").value(2));
        mockMvc.perform(get("/authors").param("query", "URASAWA"))
                .andExpect(jsonPath("$.items[*].name", contains("Naoki Urasawa")));
    }

    @Test
    void changesOnAllVolumesOnlyWhatWasChanged() throws Exception {
        updateSeries("vinland", """
                {"name": "Vinland Saga", "authors": ["makoto yukimura"], "type": "MANGA", "publisher": "Devir"}
                """).andExpect(status().isNoContent());

        mockMvc.perform(get("/copies/{id}", first))
                .andExpect(jsonPath("$.series").value("Vinland Saga"))
                .andExpect(jsonPath("$.title").value("Vinland Saga"))
                .andExpect(jsonPath("$.type").value("MANGA"))
                // The publisher was not changed: each volume keeps its own
                .andExpect(jsonPath("$.publisher").value("Panini"));
        mockMvc.perform(get("/copies/{id}", second))
                .andExpect(jsonPath("$.title").value("Vinland: edição especial"))
                .andExpect(jsonPath("$.publisher").value("Devir"));
    }

    @Test
    void joinsTwoSeriesOnlyWhenConfirmed() throws Exception {
        updateSeries("Vinland", "{\"name\": \"monster\"}").andExpect(status().isConflict());
        updateSeries("Vinland", "{\"name\": \"Monster\", \"merge\": true}").andExpect(status().isNoContent());

        mockMvc.perform(get("/series/registry"))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].volumes").value(3));
    }

    @Test
    void writesAnEditionOnAllVolumesAndListsItApart() throws Exception {
        updateSeries("Vinland", "{\"name\": \"Vinland\", \"editionName\": \"Deluxe\"}")
                .andExpect(status().isNoContent());
        register("Vinland", "Vinland", 1, "Panini", "Makoto Yukimura");

        mockMvc.perform(get("/series/registry").param("query", "vinland"))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[0].volumes").value(1))
                .andExpect(jsonPath("$.items[1].editionName").value("Deluxe"))
                .andExpect(jsonPath("$.items[1].volumes").value(2));
        mockMvc.perform(get("/copies/{id}", second)).andExpect(jsonPath("$.editionName").value("Deluxe"));

        mockMvc.perform(delete("/series/registry").param("name", "vinland").param("editionName", "DELUXE"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/series/registry").param("query", "vinland"))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].volumes").value(1));
    }

    @Test
    void joinsTwoEditionsOnlyWhenConfirmed() throws Exception {
        register("Monster", "Monster", 2, "Panini", "Naoki Urasawa");
        updateSeries("Vinland", "{\"name\": \"Monster\", \"editionName\": \"Deluxe\"}")
                .andExpect(status().isNoContent());

        send(put("/series/registry").param("name", "Monster").param("editionName", "Deluxe"),
                "{\"name\": \"Monster\"}")
                .andExpect(status().isConflict());
        send(put("/series/registry").param("name", "Monster").param("editionName", "Deluxe"),
                "{\"name\": \"Monster\", \"merge\": true}")
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/series/registry"))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].volumes").value(4));
    }

    @Test
    void deletesAllVolumesOfASeries() throws Exception {
        mockMvc.perform(delete("/series/registry").param("name", "VINLAND")).andExpect(status().isNoContent());

        mockMvc.perform(get("/copies/{id}", first)).andExpect(status().isNotFound());
        mockMvc.perform(get("/copies/{id}", second)).andExpect(status().isNotFound());
        mockMvc.perform(get("/copies/{id}", other)).andExpect(status().isOk());
    }

    @Test
    void renamesAnAuthorOnEveryBook() throws Exception {
        mockMvc.perform(get("/authors"))
                .andExpect(jsonPath("$.items[0].name").value("makoto yukimura"))
                .andExpect(jsonPath("$.items[0].books").value(2));

        rename("/authors", "makoto yukimura", "Yukimura").andExpect(status().isNoContent());

        mockMvc.perform(get("/copies/{id}", first)).andExpect(jsonPath("$.authors", contains("Yukimura")));
        mockMvc.perform(get("/copies/{id}", second)).andExpect(jsonPath("$.authors", contains("Yukimura")));
        rename("/authors", "Yukimura", "Naoki Urasawa").andExpect(status().isConflict());
    }

    @Test
    void creditsAMergedAuthorOnlyOnceOnABook() throws Exception {
        int shared = register("Duo", null, null, null, "Makoto Yukimura", "Naoki Urasawa");

        send(put("/authors").param("name", "Makoto Yukimura"), "{\"name\": \"Naoki Urasawa\", \"merge\": true}")
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/copies/{id}", shared)).andExpect(jsonPath("$.authors", contains("Naoki Urasawa")));
    }

    @Test
    void deletingAnAuthorKeepsTheBooks() throws Exception {
        mockMvc.perform(delete("/authors").param("name", "Naoki Urasawa")).andExpect(status().isNoContent());

        mockMvc.perform(get("/copies/{id}", other)).andExpect(jsonPath("$.authors", empty()));
    }

    @Test
    void renamesAndDeletesAPersonWithTheirHistory() throws Exception {
        lend(first, "Ana");
        lend(other, "Bia");
        mockMvc.perform(delete("/people").param("name", "ana")).andExpect(status().isConflict());
        send(post("/copies/" + first + "/loan/return"),
                "{\"returnedOn\": \"2026-11-03\", \"outcome\": \"RETURNED\"}")
                .andExpect(status().is2xxSuccessful());

        rename("/people", "Ana", "bia").andExpect(status().isConflict());
        rename("/people", "Ana", "Ana Lima").andExpect(status().isNoContent());
        mockMvc.perform(get("/people"))
                .andExpect(jsonPath("$.items[*].name", contains("Ana Lima", "Bia")))
                .andExpect(jsonPath("$.items[1].openLoans").value(1));

        mockMvc.perform(delete("/people").param("name", "ana lima")).andExpect(status().isNoContent());
        mockMvc.perform(get("/people")).andExpect(jsonPath("$.items[*].name", contains("Bia")));
    }

    @Test
    void refusesAnUnknownName() throws Exception {
        mockMvc.perform(delete("/authors").param("name", "Ninguém")).andExpect(status().isNotFound());
        mockMvc.perform(delete("/people").param("name", "Ninguém")).andExpect(status().isNotFound());
        updateSeries("Nenhuma", "{\"name\": \"X\"}").andExpect(status().isNotFound());
    }

    private int register(String title, String series, Integer volume, String publisher, String... authors) {
        return copies.register(new CopyRequest(title, null, List.of(authors), publisher, null, series, null, volume,
                null, null, null, null, null, null)).id();
    }

    private void lend(int copy, String person) throws Exception {
        send(post("/copies/" + copy + "/loan"),
                "{\"recipient\": \"" + person + "\", \"lentOn\": \"2026-11-02\"}")
                .andExpect(status().isCreated());
    }

    private ResultActions updateSeries(String name, String body) throws Exception {
        return send(put("/series/registry").param("name", name), body);
    }

    private ResultActions rename(String path, String from, String to) throws Exception {
        return send(put(path).param("name", from), "{\"name\": \"" + to + "\"}");
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
