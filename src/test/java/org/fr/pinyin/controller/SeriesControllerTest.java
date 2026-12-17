package org.fr.pinyin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import java.util.Set;
import org.fr.pinyin.IntegrationTest;
import org.fr.pinyin.domain.WorkType;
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
    void registersEveryVolumeAlikeAndNumberedFromTheFirst() throws Exception {
        registerSeries("""
                {"title": "Vinland Saga", "series": "Vinland", "volumes": 3, "type": "MANGA",
                 "authors": ["Makoto Yukimura"], "publisher": "Panini"}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.registered").value(3))
                .andExpect(jsonPath("$.skippedVolumes", empty()));

        ResultActions found = mockMvc.perform(get("/copies?query=vinland&sort=SHELF"));
        found.andExpect(jsonPath("$.items[*].volume", contains(1, 2, 3)))
                .andExpect(jsonPath("$.items[*].series", contains("Vinland", "Vinland", "Vinland")))
                .andExpect(jsonPath("$.items[*].title", contains("Vinland Saga", "Vinland Saga", "Vinland Saga")));
        List<String> colors = JsonPath.read(found.andReturn().getResponse().getContentAsString(),
                "$.items[*].fallbackCoverColor");
        assertThat(Set.copyOf(colors)).hasSize(1);
    }

    @Test
    void skipsTheVolumesAlreadyInTheCollection() throws Exception {
        registerSeries("""
                {"title": "Akira", "volumes": 2}
                """);

        registerSeries("""
                {"title": "AKIRA", "volumes": 4}
                """)
                .andExpect(jsonPath("$.registered").value(2))
                .andExpect(jsonPath("$.skippedVolumes", contains(1, 2)));
    }

    @Test
    void keepsTheSameSeriesInAnotherEditionApart() throws Exception {
        registerSeries("{\"title\": \"Soul Eater\", \"volumes\": 2}");

        registerSeries("""
                {"title": "Soul Eater", "editionName": "Perfect Edition", "volumes": 3}
                """)
                .andExpect(jsonPath("$.registered").value(3))
                .andExpect(jsonPath("$.skippedVolumes", empty()));
        registerSeries("""
                {"title": "soul eater", "editionName": "PERFECT EDITION", "volumes": 3}
                """)
                .andExpect(jsonPath("$.registered").value(0));

        search("soul")
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].editionName").isEmpty())
                .andExpect(jsonPath("$[1].editionName").value("Perfect Edition"));
    }

    @Test
    void namesTheSeriesAfterTheTitleWhenItIsNotGiven() throws Exception {
        registerSeries("""
                {"title": "Sandman", "series": " ", "volumes": 1}
                """);

        search("sand").andExpect(jsonPath("$[*].name", contains("Sandman")));
    }

    @Test
    void refusesNoVolumeTooManyAndNoTitle() throws Exception {
        for (String body : List.of("{\"title\": \"A\"}", "{\"title\": \"A\", \"volumes\": 0}",
                "{\"title\": \"A\", \"volumes\": 201}")) {
            registerSeries(body)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.fields[0].field").value("volumes"));
        }
        registerSeries("{\"volumes\": 2}").andExpect(jsonPath("$.fields[0].field").value("title"));
    }

    @Test
    void requiresTheToken() throws Exception {
        mockMvc.perform(get("/series").header(HttpHeaders.AUTHORIZATION, ""))
                .andExpect(status().isUnauthorized());
    }

    private ResultActions registerSeries(String body) throws Exception {
        return mockMvc.perform(post("/series/copies").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private void register(String title, String series, String publisher, String author) {
        service.register(new CopyRequest(title, WorkType.COMIC, List.of(author), publisher, null, series, null, null, null, null, null, null, null, null));
    }

    private ResultActions search(String query) throws Exception {
        return mockMvc.perform(get("/series").param("query", query));
    }
}
