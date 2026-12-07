package org.fr.pinyin.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.fr.pinyin.CopyFixtures;
import org.fr.pinyin.domain.Copy;
import org.junit.jupiter.api.Test;

class CopyMapperTest {

    private final CopyMapper mapper = new CopyMapper(new EditionMapper(new WorkMapper()));

    @Test
    void keepsEverythingOnARoundTrip() {
        assertSurvivesRoundTrip(CopyFixtures.withAllInformation());
    }

    @Test
    void keepsMissingInformationEmpty() {
        assertSurvivesRoundTrip(CopyFixtures.withOnlyATitle());
    }

    private void assertSurvivesRoundTrip(Copy copy) {
        assertThat(mapper.toDomain(mapper.toEntity(copy))).usingRecursiveComparison().isEqualTo(copy);
    }
}
