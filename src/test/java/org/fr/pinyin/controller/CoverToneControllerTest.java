package org.fr.pinyin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.fr.pinyin.IntegrationTest;
import org.fr.pinyin.domain.CoverPalette;
import org.fr.pinyin.domain.WorkType;
import org.fr.pinyin.dto.CopyRequest;
import org.fr.pinyin.repository.CustomToneRepository;
import org.fr.pinyin.service.CopyService;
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
class CoverToneControllerTest extends IntegrationTest {

    /** The text written on the covers. */
    private static final String TEXT_COLOR = "#FDF6E3";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CopyService copies;

    @Autowired
    private CustomToneRepository customTones;

    @Test
    void offersThePaletteWithTheOriginalTonesInUse() throws Exception {
        mockMvc.perform(get("/cover-tones"))
                .andExpect(jsonPath("$.available", hasSize(CoverPalette.AVAILABLE.size())))
                .andExpect(jsonPath("$.selected", hasSize(CoverPalette.ORIGINAL.size())));
    }

    @Test
    void drawsNewBooksAmongTheChosenTones() throws Exception {
        choose("\"#1C1C1C\"").andExpect(jsonPath("$.selected", contains("#1C1C1C")));

        assertThat(register().fallbackCoverColor()).isEqualTo("#1C1C1C");
    }

    @Test
    void keepsTheTonesChosenAgainAndDropsTheOthers() throws Exception {
        choose("\"#1C1C1C\",\"#4A4A4A\"");

        choose("\"#4A4A4A\"").andExpect(jsonPath("$.selected", contains("#4A4A4A")));
    }

    @Test
    void changesTheRegisteredBooksOnlyWhenAsked() throws Exception {
        choose("\"#125E73\"");
        Integer id = register().id();

        choose("\"#8A4B14\"");
        assertThat(copies.findById(id).fallbackCoverColor()).isEqualTo("#125E73");

        mockMvc.perform(post("/cover-tones/application")).andExpect(status().isNoContent());
        assertThat(copies.findById(id).fallbackCoverColor()).isEqualTo("#8A4B14");
    }

    @Test
    void refusesToneOutsideThePaletteAndAnEmptyChoice() throws Exception {
        choose("\"#FFFFFF\"").andExpect(status().isBadRequest());
        choose("").andExpect(status().isBadRequest());
    }

    @Test
    void savesATonePickedByTheUserOnlyOnceAndInCapitals() throws Exception {
        save("#a1b2c3").andExpect(status().isOk()).andExpect(jsonPath("$.color").value("#A1B2C3"));
        save("#A1B2C3").andExpect(status().isOk());

        mockMvc.perform(get("/cover-tones/saved"))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void pagesTheSavedTonesInTheOrderTheyWereSaved() throws Exception {
        save("#101010");
        save("#202020");
        save("#303030");

        mockMvc.perform(get("/cover-tones/saved").param("page", "1").param("size", "2"))
                .andExpect(jsonPath("$.items[*].color", contains("#303030")))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void refusesToSaveWhatIsNotAColorOrIsAlreadyInThePalette() throws Exception {
        save("azul").andExpect(status().isBadRequest());
        save("#FFF").andExpect(status().isBadRequest());
        save(CoverPalette.AVAILABLE.get(0)).andExpect(status().isBadRequest());
    }

    @Test
    void drawsNewBooksWithASavedToneOnceItIsChosen() throws Exception {
        save("#FFEEDD");
        mockMvc.perform(get("/cover-tones"))
                .andExpect(jsonPath("$.selected", hasSize(CoverPalette.ORIGINAL.size())));

        choose("\"#FFEEDD\"").andExpect(jsonPath("$.selected", contains("#FFEEDD")));

        assertThat(register().fallbackCoverColor()).isEqualTo("#FFEEDD");
    }

    @Test
    void forgetsADeletedToneAndKeepsTheColorOfTheBooks() throws Exception {
        save("#FFEEDD");
        choose("\"#FFEEDD\"");
        Integer bookId = register().id();
        Integer toneId = customTones.findByColor("#FFEEDD").orElseThrow().getId();

        mockMvc.perform(delete("/cover-tones/saved/{id}", toneId)).andExpect(status().isNoContent());

        mockMvc.perform(get("/cover-tones"))
                .andExpect(jsonPath("$.selected", hasSize(CoverPalette.ORIGINAL.size())));
        assertThat(copies.findById(bookId).fallbackCoverColor()).isEqualTo("#FFEEDD");
        mockMvc.perform(delete("/cover-tones/saved/{id}", toneId)).andExpect(status().isNotFound());
    }

    @Test
    void offersOnlyTonesOnWhichTheTextCanBeRead() {
        assertThat(CoverPalette.AVAILABLE).containsAll(CoverPalette.ORIGINAL).allSatisfy(tone ->
                assertThat(contrast(TEXT_COLOR, tone)).isGreaterThan(4.5));
    }

    @Test
    void requiresTheToken() throws Exception {
        mockMvc.perform(get("/cover-tones").header(HttpHeaders.AUTHORIZATION, ""))
                .andExpect(status().isUnauthorized());
    }

    private ResultActions choose(String tones) throws Exception {
        return mockMvc.perform(put("/cover-tones")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"selected\":[" + tones + "]}"));
    }

    private ResultActions save(String color) throws Exception {
        return mockMvc.perform(post("/cover-tones/saved")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"color\":\"" + color + "\"}"));
    }

    private org.fr.pinyin.dto.CopyResponse register() {
        return copies.register(new CopyRequest("Duna", WorkType.BOOK, List.of(), null, null, null, null, null,
                null, null, null, null, null, null, null));
    }

    /** As the accessibility guidelines measure it, from 1 (the same color) to 21. */
    private static double contrast(String light, String dark) {
        return (luminance(light) + 0.05) / (luminance(dark) + 0.05);
    }

    private static double luminance(String color) {
        return 0.2126 * channel(color, 1) + 0.7152 * channel(color, 3) + 0.0722 * channel(color, 5);
    }

    private static double channel(String color, int start) {
        double value = Integer.parseInt(color.substring(start, start + 2), 16) / 255.0;
        return value <= 0.03928 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
    }
}
