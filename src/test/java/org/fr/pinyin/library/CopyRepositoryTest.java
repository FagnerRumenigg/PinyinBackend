package org.fr.pinyin.library;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.fr.pinyin.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class CopyRepositoryTest extends IntegrationTest {

    private static final Instant CREATED_AT = Instant.parse("2026-12-07T12:00:00Z");
    private static final String COLOR = "#214E32";

    @Autowired
    private CopyRepository copies;

    @Autowired
    private EntityManager entityManager;

    @Test
    void savesCopyWithOnlyATitle() {
        Copy saved = copies.save(new Copy(new Edition(new Work("Duna"), COLOR), CREATED_AT));

        Copy found = reload(saved);

        assertThat(found.getEdition().getWork().getTitle()).isEqualTo("Duna");
        assertThat(found.getEdition().getDetails()).isEqualTo(EditionDetails.empty());
        assertThat(found.getCreatedAt()).isEqualTo(CREATED_AT);
        assertThat(found.getAcquiredOn()).isNull();
    }

    @Test
    void savesAllOptionalInformation() {
        Work work = new Work("Uzumaki");
        work.classifyAs(WorkType.MANGA);
        work.creditTo(List.of("Junji Ito", "Outro autor"));
        Edition edition = new Edition(work, COLOR);
        EditionDetails details = new EditionDetails(
                "Devir", "Português", "Capa dura", new Isbn("9788595084742"), "Uzumaki", Volume.single());
        edition.describe(details);
        Copy copy = new Copy(edition, CREATED_AT);
        copy.recordAcquisition(LocalDate.of(2026, 11, 20));
        copy.annotate("Presente");

        Copy found = reload(copies.save(copy));

        assertThat(found.getEdition().getWork().getType()).isEqualTo(WorkType.MANGA);
        assertThat(found.getEdition().getWork().getAuthors()).containsExactly("Junji Ito", "Outro autor");
        assertThat(found.getEdition().getDetails()).isEqualTo(details);
        assertThat(found.getAcquiredOn()).isEqualTo(LocalDate.of(2026, 11, 20));
        assertThat(found.getNotes()).isEqualTo("Presente");
    }

    private Copy reload(Copy copy) {
        entityManager.flush();
        entityManager.clear();
        return copies.findById(copy.getId()).orElseThrow();
    }
}
