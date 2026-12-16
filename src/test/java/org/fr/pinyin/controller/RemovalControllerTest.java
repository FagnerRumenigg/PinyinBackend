package org.fr.pinyin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import java.util.List;
import org.fr.pinyin.IntegrationTest;
import org.fr.pinyin.dto.CopyRequest;
import org.fr.pinyin.service.CopyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureMockMvc
@Transactional
class RemovalControllerTest extends IntegrationTest {

    private static final int UNKNOWN_ID = 999_999;
    private static final String DONATED = """
            {"removedOn": "2026-11-17", "reason": "DONATED", "note": "Para a biblioteca do bairro."}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CopyService copies;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private int hobbit;
    private int dune;

    @BeforeEach
    void registerCopies() {
        hobbit = register("O Hobbit", "Terra-média");
        dune = register("Duna", null);
    }

    @Test
    void takesTheCopyOutOfTheShelfSearchAndSeries() throws Exception {
        remove(hobbit, DONATED)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reason").value("DONATED"));

        mockMvc.perform(get("/copies"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[*].title", contains("Duna")));
        mockMvc.perform(get("/copies").param("query", "hobbit"))
                .andExpect(jsonPath("$.items", empty()));
        mockMvc.perform(get("/series")).andExpect(jsonPath("$", empty()));
    }

    @Test
    void stillShowsTheDetailsWithTheDeparture() throws Exception {
        remove(hobbit, DONATED);

        mockMvc.perform(get("/copies/{id}", hobbit))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.removal.removedOn").value("2026-11-17"))
                .andExpect(jsonPath("$.removal.note").value("Para a biblioteca do bairro."));
        mockMvc.perform(get("/copies/{id}", dune)).andExpect(jsonPath("$.removal", nullValue()));
    }

    @Test
    void acceptsADepartureWithOnlyTheDate() throws Exception {
        remove(hobbit, """
                {"removedOn": "2026-11-17", "note": "  "}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reason", nullValue()))
                .andExpect(jsonPath("$.note", nullValue()));
    }

    @Test
    void restoresTheSameCopyKeepingTheRecord() throws Exception {
        remove(hobbit, DONATED);

        restore(hobbit).andExpect(status().isNoContent());
        entityManager.flush();

        mockMvc.perform(get("/copies").param("query", "hobbit"))
                .andExpect(jsonPath("$.items[0].id").value(hobbit));
        mockMvc.perform(get("/removals")).andExpect(jsonPath("$.items", empty()));
        assertThat(jdbcTemplate.queryForObject(
                "SELECT count(*) FROM copy_removal WHERE restored_at IS NOT NULL", Integer.class))
                .isOne();
    }

    @Test
    void canLeaveAgainAfterBeingRestored() throws Exception {
        remove(hobbit, DONATED);
        restore(hobbit);
        entityManager.flush();

        remove(hobbit, DONATED).andExpect(status().isCreated());
    }

    @Test
    void refusesWhatDoesNotFitTheSituationOfTheCopy() throws Exception {
        restore(hobbit)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("O exemplar " + hobbit + " já está no acervo."));
        remove(hobbit, DONATED);

        remove(hobbit, DONATED).andExpect(status().isConflict());
        mockMvc.perform(put("/copies/{id}", hobbit)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Outro título"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsInvalidDepartures() throws Exception {
        remove(hobbit, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("removedOn"));
        remove(hobbit, """
                {"removedOn": "2999-01-01"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].message").value("A data da saída não pode estar no futuro."));
        remove(hobbit, """
                {"removedOn": "2026-11-17", "reason": "STOLEN"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("reason"));
    }

    @Test
    void answersNotFoundForAnUnknownCopy() throws Exception {
        remove(UNKNOWN_ID, DONATED).andExpect(status().isNotFound());
        restore(UNKNOWN_ID).andExpect(status().isNotFound());
    }

    @Test
    void listsTheDeparturesWithFilterSearchAndOrder() throws Exception {
        remove(hobbit, DONATED);
        remove(dune, """
                {"removedOn": "2026-10-02", "reason": "SOLD"}
                """);

        departures("sort", "RECENT").andExpect(jsonPath("$.items[*].copy.title", contains("O Hobbit", "Duna")));
        departures("sort", "OLDEST").andExpect(jsonPath("$.items[*].copy.title", contains("Duna", "O Hobbit")));
        departures("sort", "TITLE").andExpect(jsonPath("$.items[*].copy.title", contains("Duna", "O Hobbit")));
        departures("reason", "SOLD")
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].removal.removedOn").value("2026-10-02"));
        departures("query", "HOBB").andExpect(jsonPath("$.items[*].copy.title", contains("O Hobbit")));
        departures("size", "1").andExpect(jsonPath("$.totalPages").value(2));
        departures("reason", "STOLEN").andExpect(status().isBadRequest());
    }

    private int register(String title, String series) {
        return copies.register(new CopyRequest(
                        title, null, List.of(), null, null, null, null, series, null, null, null, null, null, null, null))
                .id();
    }

    private ResultActions remove(int id, String body) throws Exception {
        return mockMvc.perform(
                post("/copies/{id}/removal", id).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions restore(int id) throws Exception {
        return mockMvc.perform(delete("/copies/{id}/removal", id));
    }

    private ResultActions departures(String parameter, String value) throws Exception {
        return mockMvc.perform(get("/removals").param(parameter, value));
    }
}
