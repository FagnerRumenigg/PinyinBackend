package org.fr.pinyin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import org.fr.pinyin.IntegrationTest;
import org.fr.pinyin.domain.WorkType;
import org.fr.pinyin.dto.CopyRequest;
import org.fr.pinyin.dto.CopyResponse;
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
class CopyDetailsTest extends IntegrationTest {

    private static final int UNKNOWN_ID = 999_999;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CopyService service;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private CopyResponse existing;

    @BeforeEach
    void registerACopy() {
        existing = service.register(new CopyRequest("Uzumaky", WorkType.BOOK, List.of("Ito", "Outro"),
                "Devir", "9788595084742", "Série antiga", null, 1,
                LocalDate.of(2026, 11, 20), "Presente", null, null, null, null));
        synchronizeWithDatabase();
    }

    @Test
    void showsTheDetails() throws Exception {
        find(existing.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Uzumaky"))
                .andExpect(jsonPath("$.authors", contains("Ito", "Outro")))
                .andExpect(jsonPath("$.notes").value("Presente"));
    }

    @Test
    void storesAndShowsHowManyPagesTheVolumeHas() throws Exception {
        update(existing.id(), """
                {"title": "Uzumaki", "pages": 224}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pages").value(224));
        synchronizeWithDatabase();

        find(existing.id()).andExpect(jsonPath("$.pages").value(224));
    }

    @Test
    void leavesThePagesEmptyUntilTheyAreInformed() throws Exception {
        find(existing.id()).andExpect(jsonPath("$.pages").doesNotExist());
    }

    @Test
    void rejectsPagesThatAreNotPositive() throws Exception {
        update(existing.id(), """
                {"title": "Uzumaki", "pages": 0}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("pages"));
    }

    @Test
    void replacesTheInformationKeepingCoverColorAndCreationDate() throws Exception {
        update(existing.id(), """
                {"title": "Uzumaki", "type": "MANGA", "authors": ["Junji Ito"], "volume": 0}
                """)
                .andExpect(status().isOk());
        synchronizeWithDatabase();

        CopyResponse updated = service.findById(existing.id());

        assertThat(updated.title()).isEqualTo("Uzumaki");
        assertThat(updated.type()).isEqualTo(WorkType.MANGA);
        assertThat(updated.authors()).containsExactly("Junji Ito");
        assertThat(updated.volume()).isZero();
        assertThat(updated.publisher()).isNull();
        assertThat(updated.isbn()).isNull();
        assertThat(updated.acquiredOn()).isNull();
        assertThat(updated.fallbackCoverColor()).isEqualTo(existing.fallbackCoverColor());
        assertThat(updated.createdAt()).isEqualTo(existing.createdAt());
    }

    @Test
    void changesTheSameRecordsInsteadOfCreatingOthers() throws Exception {
        int works = count("work");
        int editions = count("edition");

        update(existing.id(), """
                {"title": "Uzumaki"}
                """);
        synchronizeWithDatabase();

        assertThat(count("work")).isEqualTo(works);
        assertThat(count("edition")).isEqualTo(editions);
    }

    @Test
    void findsTheCopyByItsNewTitle() throws Exception {
        update(existing.id(), """
                {"title": "Espiral"}
                """);
        synchronizeWithDatabase();

        mockMvc.perform(get("/copies").param("query", "espiral"))
                .andExpect(jsonPath("$.items[0].id").value(existing.id()));
    }

    @Test
    void rejectsInvalidInformation() throws Exception {
        update(existing.id(), """
                {"title": ""}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("title"));
    }

    @Test
    void answersNotFoundForAnUnknownCopy() throws Exception {
        find(UNKNOWN_ID)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Exemplar 999999 não encontrado."));
        update(UNKNOWN_ID, """
                {"title": "Duna"}
                """)
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsAnIdThatIsNotANumber() throws Exception {
        mockMvc.perform(get("/copies/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("id"));
    }

    private ResultActions find(int id) throws Exception {
        return mockMvc.perform(get("/copies/{id}", id));
    }

    private ResultActions update(int id, String body) throws Exception {
        return mockMvc.perform(put("/copies/{id}", id).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private void synchronizeWithDatabase() {
        entityManager.flush();
        entityManager.clear();
    }

    private int count(String table) {
        return jdbcTemplate.queryForObject("SELECT count(*) FROM " + table, Integer.class);
    }
}
