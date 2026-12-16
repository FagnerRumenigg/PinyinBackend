package org.fr.pinyin.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.stream.IntStream;
import org.fr.pinyin.IntegrationTest;
import org.fr.pinyin.domain.WorkType;
import org.fr.pinyin.dto.CopyRequest;
import org.fr.pinyin.service.CopyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureMockMvc
@Transactional
class SuggestionControllerTest extends IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CopyService service;

    @BeforeEach
    void registerCopies() {
        register("devir", "Português", "Brochura", "Joe Hill", "Gabriel Rodríguez");
        register("Panini", "Inglês", null, "Ram V");
        register("Devir", "português", "Capa dura", "Joe Hill");
    }

    @Test
    void listsEachValueOnceAsLastWrittenTheMostRecentFirst() throws Exception {
        search("PUBLISHER", "").andExpect(jsonPath("$", contains("Devir", "Panini")));
        search("LANGUAGE", "").andExpect(jsonPath("$", contains("português", "Inglês")));
        search("FORMAT", "").andExpect(jsonPath("$", contains("Capa dura", "Brochura")));
    }

    @Test
    void listsEveryAuthor() throws Exception {
        search("AUTHOR", "")
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0]").value("Joe Hill"));
    }

    @Test
    void findsPartOfAValueIgnoringCaseAndAccents() throws Exception {
        search("AUTHOR", "RODRIG").andExpect(jsonPath("$", contains("Gabriel Rodríguez")));
        search("LANGUAGE", "ingles").andExpect(jsonPath("$", contains("Inglês")));
    }

    @Test
    void returnsAnEmptyListWhenNothingMatches() throws Exception {
        search("PUBLISHER", "inexistente").andExpect(status().isOk()).andExpect(jsonPath("$", empty()));
        search("PUBLISHER", "%").andExpect(jsonPath("$", empty()));
    }

    @Test
    void returnsAtMostTwentyValues() throws Exception {
        IntStream.range(0, 25).forEach(number -> register("Editora " + number, null, null, "Alguém"));

        search("PUBLISHER", "").andExpect(jsonPath("$", hasSize(20)));
    }

    @Test
    void requiresAKnownField() throws Exception {
        mockMvc.perform(get("/suggestions"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("field"));
        search("ISBN", "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("field"));
    }

    @Test
    void requiresTheToken() throws Exception {
        mockMvc.perform(get("/suggestions").param("field", "PUBLISHER").header(HttpHeaders.AUTHORIZATION, ""))
                .andExpect(status().isUnauthorized());
    }

    private void register(String publisher, String language, String format, String... authors) {
        service.register(new CopyRequest("Título", WorkType.COMIC, List.of(authors), publisher,
                language, format, null, null, null, null, null, null, null, null, null));
    }

    private ResultActions search(String field, String query) throws Exception {
        return mockMvc.perform(get("/suggestions").param("field", field).param("query", query));
    }
}
