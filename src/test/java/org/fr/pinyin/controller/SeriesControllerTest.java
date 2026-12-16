package org.fr.pinyin.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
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
class SeriesControllerTest extends IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CopyService service;

    @BeforeEach
    void registerCopies() {
        register("Bem-vindo a Lovecraft", "Locke & Key", "Devir", "Joe Hill");
        register("Épico", "Épicos", null, "Anônimo");
        register("Jogos mentais", "locke & key", "Panini", "Joe Hill");
        register("Sem série", null, "Aleph", "Alguém");
    }

    @Test
    void listsEachSeriesOnceInAlphabeticalOrder() throws Exception {
        search("")
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].name", contains("Épicos", "locke & key")));
    }

    @Test
    void describesASeriesByTheLastCopyRegistered() throws Exception {
        search("lock")
                .andExpect(jsonPath("$[0].publisher").value("Panini"))
                .andExpect(jsonPath("$[0].language").value("Português"))
                .andExpect(jsonPath("$[0].format").value("Capa dura"))
                .andExpect(jsonPath("$[0].type").value("COMIC"))
                .andExpect(jsonPath("$[0].authors", contains("Joe Hill")));
    }

    @Test
    void findsPartOfANameIgnoringCaseAndAccents() throws Exception {
        search("EPIC").andExpect(jsonPath("$[*].name", contains("Épicos")));
    }

    @Test
    void returnsAnEmptyListWhenNothingMatches() throws Exception {
        search("inexistente").andExpect(status().isOk()).andExpect(jsonPath("$", empty()));
        search("%").andExpect(jsonPath("$", empty()));
    }

    @Test
    void requiresTheToken() throws Exception {
        mockMvc.perform(get("/series").header(HttpHeaders.AUTHORIZATION, ""))
                .andExpect(status().isUnauthorized());
    }

    private void register(String title, String series, String publisher, String author) {
        service.register(new CopyRequest(title, WorkType.COMIC, List.of(author), publisher,
                "Português", "Capa dura", null, series, null, null, null, null, null, null, null));
    }

    private ResultActions search(String query) throws Exception {
        return mockMvc.perform(get("/series").param("query", query));
    }
}
