package org.fr.pinyin;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class PinyinApplicationTests extends IntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void enforcesForeignKeys() {
        assertThat(pragma("foreign_keys")).isEqualTo("1");
    }

    @Test
    void usesWriteAheadLogging() {
        assertThat(pragma("journal_mode")).isEqualTo("wal");
    }

    private String pragma(String name) {
        return jdbcTemplate.queryForObject("PRAGMA " + name, String.class);
    }
}
