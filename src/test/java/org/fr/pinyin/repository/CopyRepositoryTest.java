package org.fr.pinyin.repository;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import org.fr.pinyin.CopyFixtures;
import org.fr.pinyin.IntegrationTest;
import org.fr.pinyin.domain.Copy;
import org.fr.pinyin.mapper.CopyMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class CopyRepositoryTest extends IntegrationTest {

    @Autowired
    private CopyRepository copies;

    @Autowired
    private CopyMapper mapper;

    @Autowired
    private EntityManager entityManager;

    @Test
    void savesCopyWithOnlyATitle() {
        assertPersisted(CopyFixtures.withOnlyATitle());
    }

    @Test
    void savesAllOptionalInformation() {
        assertPersisted(CopyFixtures.withAllInformation());
    }

    private void assertPersisted(Copy copy) {
        Integer id = copies.save(mapper.toEntity(copy)).getId();
        entityManager.flush();
        entityManager.clear();

        Copy found = mapper.toDomain(copies.findById(id).orElseThrow());

        assertThat(found.getId()).isEqualTo(id);
        assertThat(found)
                .usingRecursiveComparison()
                .ignoringFields("id", "edition.id", "edition.work.id")
                .isEqualTo(copy);
    }
}
