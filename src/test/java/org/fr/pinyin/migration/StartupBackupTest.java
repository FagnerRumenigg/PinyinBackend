package org.fr.pinyin.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.flywaydb.core.Flyway;
import org.fr.pinyin.PinyinApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;

class StartupBackupTest {

    @TempDir
    Path directory;

    @Test
    void copiesAnOldDatabaseWhenTheApplicationStarts() throws IOException {
        Path database = directory.resolve("pinyin.db");
        Flyway.configure().dataSource("jdbc:sqlite:" + database, null, null).target("1").load().migrate();

        new SpringApplicationBuilder(PinyinApplication.class)
                .run(
                        "--PINYIN_DATABASE=" + database,
                        "--SERVER_PORT=0",
                        "--PINYIN_API_TOKEN=" + "t".repeat(32))
                .close();

        try (Stream<Path> copies = Files.list(directory.resolve("backups"))) {
            assertThat(copies).singleElement().asString().endsWith("-v1.db");
        }
    }
}
