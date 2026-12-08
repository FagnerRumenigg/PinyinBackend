package org.fr.pinyin.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Stream;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BackupBeforeMigrationTest {

    private static final Instant NOW = Instant.parse("2026-12-08T15:30:00Z");

    @TempDir
    Path directory;

    private Path database;
    private Path backups;

    @BeforeEach
    void locateTheDatabase() {
        database = directory.resolve("pinyin.db");
        backups = directory.resolve("backups");
    }

    @Test
    void doesNotCopyANewDatabase() {
        start("2", NOW);

        assertThat(backups).doesNotExist();
    }

    @Test
    void doesNotCopyWhenThereIsNothingToMigrate() {
        start("2", NOW);

        start("2", NOW);

        assertThat(backups).doesNotExist();
    }

    @Test
    void copiesTheDataAsItWasBeforeTheMigration() throws SQLException, IOException {
        start("1", NOW);
        execute("INSERT INTO work (id, title) VALUES (1, 'Duna')");

        start("2", NOW);

        Path copy = backups.resolve("pinyin-20261208-153000-000-v1.db");
        assertThat(copies()).containsExactly(copy);
        assertThat(readText(copy, "SELECT title FROM work")).isEqualTo("Duna");
        assertThat(readText(copy, "SELECT count(*) FROM pragma_table_info('work') WHERE name = 'search_title'"))
                .isEqualTo("0");
        assertThat(schemaVersion()).isEqualTo("2");
    }

    @Test
    void keepsOnlyTheNewestCopies() throws IOException {
        Files.createDirectories(backups);
        for (int day = 1; day <= DatabaseBackup.COPIES_KEPT; day++) {
            Files.createFile(backups.resolve("pinyin-2026010%d-000000-000-v1.db".formatted(day)));
        }
        start("1", NOW);

        start("2", NOW);

        assertThat(copies()).extracting(file -> file.getFileName().toString())
                .containsExactlyInAnyOrder(
                        "pinyin-20260102-000000-000-v1.db",
                        "pinyin-20260103-000000-000-v1.db",
                        "pinyin-20261208-153000-000-v1.db");
    }

    @Test
    void doesNotMigrateWhenTheCopyFails() throws IOException {
        start("1", NOW);
        // A file where the folder should be makes the copy impossible
        Files.createFile(backups);

        assertThatThrownBy(() -> start("2", NOW)).isInstanceOf(IllegalStateException.class);
        assertThat(schemaVersion()).isEqualTo("1");
    }

    private void start(String version, Instant now) {
        DatabaseBackup backup = new DatabaseBackup(database, Clock.fixed(now, ZoneOffset.UTC));
        new BackupBeforeMigration(backup).migrate(flyway(version));
    }

    private Flyway flyway(String version) {
        return Flyway.configure().dataSource(url(database), null, null).target(version).load();
    }

    private String schemaVersion() {
        return flyway("2").info().current().getVersion().getVersion();
    }

    private List<Path> copies() throws IOException {
        try (Stream<Path> files = Files.list(backups)) {
            return files.toList();
        }
    }

    private String url(Path file) {
        return "jdbc:sqlite:" + file;
    }

    private void execute(String sql) throws SQLException {
        try (Connection connection = DriverManager.getConnection(url(database));
                Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private String readText(Path file, String query) throws SQLException {
        try (Connection connection = DriverManager.getConnection(url(file));
                Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery(query)) {
            rows.next();
            return rows.getString(1);
        }
    }
}
