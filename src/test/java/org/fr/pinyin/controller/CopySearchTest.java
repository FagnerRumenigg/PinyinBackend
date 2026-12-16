package org.fr.pinyin.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.fr.pinyin.IntegrationTest;
import org.fr.pinyin.dto.CopyRequest;
import org.fr.pinyin.service.CopyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureMockMvc
@Transactional
class CopySearchTest extends IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CopyService service;

    @BeforeEach
    void registerCopies() {
        register("Zumbis", null, null, null);
        register("Épico de Gilgamés", "978-85-95084-74-2", null, null);
        register("Chaves: volume dois", null, "Locke & Key", 2);
        register("Bem-vindo a Lovecraft", null, "Locke & Key", 1);
        register("100% Amor", null, null, null);
    }

    @Test
    void listsEverythingKeepingSeriesTogetherByVolume() throws Exception {
        search()
                .andExpect(jsonPath("$.items[*].title", contains(
                        "100% Amor", "Épico de Gilgamés", "Bem-vindo a Lovecraft", "Chaves: volume dois", "Zumbis")))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(24))
                .andExpect(jsonPath("$.totalElements").value(5));
    }

    @Test
    void findsPartOfATitleIgnoringCaseAndAccents() throws Exception {
        search("query", "EPICO").andExpect(jsonPath("$.items[*].title", contains("Épico de Gilgamés")));
        search("query", "gilgamés").andExpect(jsonPath("$.items[*].title", contains("Épico de Gilgamés")));
    }

    @Test
    void findsByIsbnWithOrWithoutSeparators() throws Exception {
        search("query", "9788595084742").andExpect(jsonPath("$.items[*].title", contains("Épico de Gilgamés")));
        search("query", "978-85-95084-74-2").andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void treatsWildcardsAsPlainText() throws Exception {
        search("query", "%").andExpect(jsonPath("$.items[*].title", contains("100% Amor")));
        search("query", "_").andExpect(jsonPath("$.items", empty()));
    }

    @Test
    void paginates() throws Exception {
        search("page", "2", "size", "2")
                .andExpect(jsonPath("$.items[*].title", contains("Zumbis")))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void sortsByTitleBothWaysIgnoringSeries() throws Exception {
        search("sort", "TITLE")
                .andExpect(jsonPath("$.items[*].title", contains(
                        "100% Amor", "Bem-vindo a Lovecraft", "Chaves: volume dois", "Épico de Gilgamés", "Zumbis")));
        search("sort", "TITLE_DESC")
                .andExpect(jsonPath("$.items[*].title", contains(
                        "Zumbis", "Épico de Gilgamés", "Chaves: volume dois", "Bem-vindo a Lovecraft", "100% Amor")));
    }

    @Test
    void sortsTheLastRegisteredFirstAcrossPages() throws Exception {
        search("sort", "NEWEST", "size", "2")
                .andExpect(jsonPath("$.items[*].title", contains("100% Amor", "Bem-vindo a Lovecraft")));
        search("sort", "NEWEST", "size", "2", "page", "1")
                .andExpect(jsonPath("$.items[*].title", contains("Chaves: volume dois", "Épico de Gilgamés")));
    }

    @Test
    void rejectsAnUnknownOrder() throws Exception {
        search("sort", "PRICE")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("sort"))
                .andExpect(jsonPath("$.fields[0].message").value("Valor inválido."));
    }

    @Test
    void returnsAnEmptyPageWhenNothingMatches() throws Exception {
        search("query", "inexistente")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", empty()))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void rejectsInvalidPagination() throws Exception {
        search("size", "101")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].message").value("O tamanho máximo é 100."));
        search("page", "abc")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("page"))
                .andExpect(jsonPath("$.fields[0].message").value("Valor inválido."));
    }

    private void register(String title, String isbn, String series, Integer volume) {
        service.register(new CopyRequest(
                title, null, null, null, null, null, isbn, series, volume, null, null, null, null, null, null));
    }

    private ResultActions search(String... parameters) throws Exception {
        MockHttpServletRequestBuilder request = get("/copies");
        for (int index = 0; index < parameters.length; index += 2) {
            request.param(parameters[index], parameters[index + 1]);
        }
        return mockMvc.perform(request);
    }
}
