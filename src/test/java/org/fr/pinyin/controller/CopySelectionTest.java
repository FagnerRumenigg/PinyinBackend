package org.fr.pinyin.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureMockMvc
@Transactional
class CopySelectionTest extends IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CopyService copies;

    private int emma;
    private int secondVolume;
    private int firstVolume;
    private int goodOmens;

    @BeforeEach
    void prepareLibrary() {
        emma = register("Emma", List.of("Jane Austen"), null, null);
        secondVolume = register("As Duas Torres", List.of("J. R. R. Tolkien"), "O Senhor dos Anéis", 2);
        firstVolume = register("A Sociedade do Anel", List.of("J. R. R. Tolkien"), "O Senhor dos Anéis", 1);
        goodOmens = register("Belas Maldições", List.of("Terry Pratchett", "Neil Gaiman"), null, null);
    }

    @Test
    void countsTheCopiesByAllSeriesAndAuthors() throws Exception {
        mockMvc.perform(get("/copies/selection"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(4))
                .andExpect(jsonPath("$.series[*].name", contains("O Senhor dos Anéis")))
                .andExpect(jsonPath("$.series[*].count", contains(2)))
                .andExpect(jsonPath("$.authors[*].name",
                        contains("J. R. R. Tolkien", "Jane Austen", "Neil Gaiman", "Terry Pratchett")))
                .andExpect(jsonPath("$.authors[*].count", contains(2, 1, 1, 1)));
    }

    @Test
    void identifiesEveryCopyInTheOrderOfTheShelf() throws Exception {
        mockMvc.perform(get("/copies/selection/ids"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", contains(firstVolume, secondVolume, goodOmens, emma)));
    }

    @Test
    void identifiesOnlyASeriesOrAnAuthor() throws Exception {
        mockMvc.perform(get("/copies/selection/ids").param("series", "O Senhor dos Anéis"))
                .andExpect(jsonPath("$", contains(firstVolume, secondVolume)));
        mockMvc.perform(get("/copies/selection/ids").param("author", "Neil Gaiman"))
                .andExpect(jsonPath("$", contains(goodOmens)));
    }

    @Test
    void countsAndIdentifiesEachEditionOfASeriesOnItsOwn() throws Exception {
        int illustrated = copies.register(new CopyRequest("As Duas Torres", WorkType.BOOK, List.of(), null, null,
                "O Senhor dos Anéis", "Ilustrada", 2, null, null, null, null, null, null)).id();

        mockMvc.perform(get("/copies/selection"))
                .andExpect(jsonPath("$.series[*].name",
                        contains("O Senhor dos Anéis", "O Senhor dos Anéis (Ilustrada)")));
        mockMvc.perform(get("/copies/selection/ids").param("series", "O Senhor dos Anéis (Ilustrada)"))
                .andExpect(jsonPath("$", contains(illustrated)));
        mockMvc.perform(get("/copies/selection/ids").param("series", "O Senhor dos Anéis"))
                .andExpect(jsonPath("$", contains(firstVolume, secondVolume)));
    }

    @Test
    void keepsToWhatWasSearched() throws Exception {
        mockMvc.perform(get("/copies/selection").param("query", "austen").param("searchAuthors", "true"))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.series", empty()));
        mockMvc.perform(get("/copies/selection/ids").param("query", "torres"))
                .andExpect(jsonPath("$", contains(secondVolume)));
    }

    private int register(String title, List<String> authors, String series, Integer volume) {
        return copies.register(new CopyRequest(title, WorkType.BOOK, authors, null, null,
                series, null, volume, null, null, null, null, null, null)).id();
    }
}
