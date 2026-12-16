package org.fr.pinyin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.awt.Color;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.fr.pinyin.ImageFixtures;
import org.fr.pinyin.IntegrationTest;
import org.fr.pinyin.domain.CoverImage;
import org.fr.pinyin.dto.CopyRequest;
import org.fr.pinyin.service.CoverColorBackfill;
import org.fr.pinyin.service.CopyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@AutoConfigureMockMvc
class CoverControllerTest extends IntegrationTest {

    private static final Color BLUE = new Color(20, 40, 122);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CopyService copies;

    @Autowired
    private CoverColorBackfill backfill;

    @Autowired
    private JdbcTemplate jdbc;

    @Value("${PINYIN_DATABASE}")
    private Path database;

    @Test
    void keepsTheCoverOfACopy() throws Exception {
        int id = register("Duna");

        send(id, MediaType.IMAGE_JPEG, ImageFixtures.jpeg()).andExpect(status().isNoContent());

        mockMvc.perform(get("/copies/{id}/cover", id))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG))
                .andExpect(content().bytes(ImageFixtures.jpeg()));
        assertThat(files()).contains(coverId(id));
        mockMvc.perform(get("/copies").param("query", "Duna"))
                .andExpect(jsonPath("$.items[0].coverId").value(coverId(id)));
    }

    @Test
    void replacesTheCoverAndDiscardsTheOldPicture() throws Exception {
        int id = register("Uzumaki");
        send(id, MediaType.IMAGE_PNG, ImageFixtures.png()).andExpect(status().isNoContent());
        String first = coverId(id);

        send(id, MediaType.parseMediaType("image/webp"), ImageFixtures.webp()).andExpect(status().isNoContent());

        assertThat(coverId(id)).isNotEqualTo(first).endsWith(".webp");
        assertThat(files()).doesNotContain(first);
    }

    @Test
    void keepsTheCoverWhenTheCopyIsEdited() throws Exception {
        int id = register("Akira");
        send(id, MediaType.IMAGE_JPEG, ImageFixtures.jpeg());
        String cover = coverId(id);

        mockMvc.perform(put("/copies/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Akira 1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coverId").value(cover));
    }

    @Test
    void showsTheBookWithTheColorOfItsPictureUntilThePictureIsRemoved() throws Exception {
        int id = register("Berserk");
        String drawn = color(id);

        send(id, MediaType.IMAGE_PNG, ImageFixtures.picture("png", BLUE, BLUE));
        assertThat(color(id)).isEqualTo("#14287A");
        mockMvc.perform(get("/copies").param("query", "Berserk"))
                .andExpect(jsonPath("$.items[0].fallbackCoverColor").value("#14287A"));

        mockMvc.perform(delete("/copies/{id}/cover", id)).andExpect(status().isNoContent());
        assertThat(color(id)).isEqualTo(drawn);
    }

    @Test
    void colorsAtStartupTheCoversThatWereSavedWithoutColor() throws Exception {
        int id = register("Monster");
        send(id, MediaType.IMAGE_PNG, ImageFixtures.picture("png", BLUE, BLUE));
        jdbc.update("UPDATE edition SET cover_color = NULL");

        backfill.run(null);

        assertThat(color(id)).isEqualTo("#14287A");
    }

    @Test
    void removesTheCover() throws Exception {
        int id = register("Sandman");
        send(id, MediaType.IMAGE_JPEG, ImageFixtures.jpeg());
        String cover = coverId(id);

        mockMvc.perform(delete("/copies/{id}/cover", id)).andExpect(status().isNoContent());

        mockMvc.perform(get("/copies/{id}", id)).andExpect(jsonPath("$.coverId", nullValue()));
        mockMvc.perform(get("/copies/{id}/cover", id)).andExpect(status().isNotFound());
        assertThat(files()).doesNotContain(cover);
    }

    @Test
    void refusesWhatIsNotAnAcceptedImage() throws Exception {
        int id = register("Maus");

        send(id, MediaType.IMAGE_JPEG, "<html></html>".getBytes())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].message").value("Use uma imagem JPG, PNG ou WebP."));
        send(id, MediaType.IMAGE_GIF, ImageFixtures.jpeg()).andExpect(status().isUnsupportedMediaType());
        mockMvc.perform(get("/copies/{id}/cover", id)).andExpect(status().isNotFound());
    }

    @Test
    void refusesAnImageThatIsTooLarge() throws Exception {
        int id = register("Watchmen");
        byte[] large = Arrays.copyOf(ImageFixtures.jpeg(), CoverImage.MAXIMUM_BYTES + 1);

        send(id, MediaType.IMAGE_JPEG, large)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].message").value("A imagem deve ter no máximo 5 MB."));
    }

    @Test
    void doesNotChangeTheCoverOfACopyThatLeft() throws Exception {
        int id = register("Persépolis");
        mockMvc.perform(post("/copies/{id}/removal", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"removedOn\": \"2026-01-10\"}"))
                .andExpect(status().isCreated());

        send(id, MediaType.IMAGE_JPEG, ImageFixtures.jpeg()).andExpect(status().isConflict());
        mockMvc.perform(delete("/copies/{id}/cover", id)).andExpect(status().isConflict());
    }

    @Test
    void saysWhenTheCopyDoesNotExist() throws Exception {
        send(999, MediaType.IMAGE_JPEG, ImageFixtures.jpeg()).andExpect(status().isNotFound());
        mockMvc.perform(get("/copies/{id}/cover", 999)).andExpect(status().isNotFound());
    }

    private int register(String title) {
        return copies.register(new CopyRequest(
                title, null, List.of(), null, null, null, null, null, null, null, null, null, null, null, null)).id();
    }

    private ResultActions send(int id, MediaType type, byte[] image) throws Exception {
        return mockMvc.perform(put("/copies/{id}/cover", id).contentType(type).content(image));
    }

    private String color(int id) throws Exception {
        String copy = mockMvc.perform(get("/copies/{id}", id)).andReturn().getResponse().getContentAsString();
        return JsonPath.read(copy, "$.fallbackCoverColor");
    }

    private String coverId(int id) throws Exception {
        String copy = mockMvc.perform(get("/copies/{id}", id)).andReturn().getResponse().getContentAsString();
        return JsonPath.read(copy, "$.coverId");
    }

    private List<String> files() throws IOException {
        try (Stream<Path> files = Files.list(database.resolveSibling("covers"))) {
            return files.map(file -> file.getFileName().toString()).toList();
        }
    }
}
