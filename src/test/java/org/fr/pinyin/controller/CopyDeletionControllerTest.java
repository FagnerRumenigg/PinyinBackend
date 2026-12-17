package org.fr.pinyin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.fr.pinyin.IntegrationTest;
import org.fr.pinyin.ImageFixtures;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

// Without a test transaction, so that what happens after the commit happens here too
@AutoConfigureMockMvc
class CopyDeletionControllerTest extends IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CopyService copies;

    @Autowired
    private JdbcTemplate jdbc;

    /** Children first, as the foreign keys require. */
    @BeforeEach
    void emptyTheLibrary() {
        List.of("shelf_copy", "shelf_row", "shelf", "wish", "loan", "copy_removal", "copy", "edition", "work")
                .forEach(table -> jdbc.update("DELETE FROM " + table));
    }

    @Test
    void deletesTheCopiesWithEverythingThatIsOnlyAboutThem() throws Exception {
        int lent = register("Duna");
        int removed = register("O Hobbit");
        int kept = register("Piranesi");
        send(put("/copies/" + lent + "/cover").contentType(MediaType.IMAGE_PNG)
                .content(ImageFixtures.png()));
        String picture = jdbc.queryForObject("SELECT cover_path FROM edition WHERE cover_path IS NOT NULL",
                String.class);
        sendJson(post("/copies/" + lent + "/loan"), "{\"recipient\": \"Ana\", \"lentOn\": \"2026-11-02\"}").andExpect(status().isCreated());
        sendJson(post("/copies/" + removed + "/removal"), "{\"removedOn\": \"2026-11-03\"}").andExpect(status().isCreated());

        delete(lent, removed, lent).andExpect(status().isNoContent());

        mockMvc.perform(get("/copies/" + lent)).andExpect(status().isNotFound());
        mockMvc.perform(get("/copies/" + removed)).andExpect(status().isNotFound());
        mockMvc.perform(get("/copies/" + kept)).andExpect(jsonPath("$.title").value("Piranesi"));
        assertThat(count("copy")).isEqualTo(1);
        assertThat(count("edition")).isEqualTo(1);
        assertThat(count("work")).isEqualTo(1);
        assertThat(count("work_author")).isEqualTo(1);
        assertThat(count("loan")).isZero();
        assertThat(count("copy_removal")).isZero();
        assertThat(covers().resolve(picture)).doesNotExist();
    }

    @Test
    void makesAWishPendingAgain() throws Exception {
        int wish = id(sendJson(post("/wishes"), "{\"title\": \"Gideon Falls\"}"));
        int copy = id(sendJson(post("/wishes/" + wish + "/acquisition"), "{\"title\": \"Gideon Falls\"}"));

        delete(copy).andExpect(status().isNoContent());

        mockMvc.perform(get("/wishes/" + wish))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.copyId").isEmpty());
    }

    @Test
    void handsThePileToTheNextCopyOfTheShelf() throws Exception {
        int first = register("Akira");
        int second = register("Berserk");
        int third = register("Monster");
        String shelf = sendJson(post("/shelves"), "{\"name\": \"Sala\"}")
                .andReturn().getResponse().getContentAsString();
        int shelfId = JsonPath.read(shelf, "$.id");
        int rowId = JsonPath.read(shelf, "$.rows[0].id");
        sendJson(post("/shelves/" + shelfId + "/rows/" + rowId + "/copies"), ids(first, second, third));
        jdbc.update("UPDATE shelf_copy SET starts_pile = 1 WHERE copy_id = ?", second);

        delete(second).andExpect(status().isNoContent());

        mockMvc.perform(get("/shelves/" + shelfId))
                .andExpect(jsonPath("$.rows[0].copies[0].id").value(first))
                .andExpect(jsonPath("$.rows[0].copies[1].id").value(third))
                .andExpect(jsonPath("$.rows[0].copies[1].startsPile").value(true));
    }

    @Test
    void deletesNothingWhenACopyDoesNotExist() throws Exception {
        int copy = register("Maus");

        delete(copy, 999_999).andExpect(status().isNotFound());

        mockMvc.perform(get("/copies/" + copy)).andExpect(status().isOk());
    }

    @Test
    void requiresTheCopiesToDelete() throws Exception {
        delete().andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields[0].field").value("copyIds"));
    }

    private int register(String title) {
        return copies.register(new CopyRequest(
                title, null, List.of("Autor"), null, null, null, null, null, null, null, null, null, null, null)).id();
    }

    private ResultActions delete(int... copyIds) throws Exception {
        return sendJson(post("/copies/deletion"), ids(copyIds));
    }

    private String ids(int... copyIds) {
        return Arrays.stream(copyIds)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining(",", "{\"copyIds\": [", "]}"));
    }

    private ResultActions send(MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request);
    }

    private ResultActions sendJson(MockHttpServletRequestBuilder request, String body) throws Exception {
        return send(request.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private int id(ResultActions result) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.id");
    }

    private int count(String table) {
        return jdbc.queryForObject("SELECT count(*) FROM " + table, Integer.class);
    }

    private Path covers() {
        Path database = Path.of(jdbc.queryForObject("SELECT file FROM pragma_database_list WHERE name = 'main'",
                String.class));
        Path directory = database.resolveSibling("covers");
        assertThat(Files.isDirectory(directory)).isTrue();
        return directory;
    }
}
