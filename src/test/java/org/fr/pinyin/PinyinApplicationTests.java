package org.fr.pinyin;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
@DirtiesContext
class PinyinApplicationTests {

    @TempDir
    static Path dataDirectory;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void useTemporaryDatabase(DynamicPropertyRegistry registry) {
        registry.add("PINYIN_DATABASE", () -> dataDirectory.resolve("pinyin.db").toString());
        registry.add("SERVER_PORT", () -> "0");
    }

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
