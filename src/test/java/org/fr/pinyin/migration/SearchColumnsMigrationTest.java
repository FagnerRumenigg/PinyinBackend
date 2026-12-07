package org.fr.pinyin.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SearchColumnsMigrationTest {

    @TempDir
    Path directory;

    @Test
    void fillsTheSearchColumnsOfExistingRows() throws SQLException {
        String url = "jdbc:sqlite:" + directory.resolve("pinyin.db");
        migrate(url, "1");
        try (Connection connection = DriverManager.getConnection(url);
                Statement statement = connection.createStatement()) {
            statement.execute("INSERT INTO work (id, title) VALUES (1, 'Épico')");
            statement.execute("INSERT INTO edition (id, work_id, series, fallback_cover_color) "
                    + "VALUES (1, 1, 'Coração', '#214E32')");
        }

        migrate(url, "2");

        assertThat(readText(url, "SELECT search_title FROM work")).isEqualTo("epico");
        assertThat(readText(url, "SELECT search_series FROM edition")).isEqualTo("coracao");
    }

    private void migrate(String url, String version) {
        Flyway.configure().dataSource(url, null, null).target(version).load().migrate();
    }

    private String readText(String url, String query) throws SQLException {
        try (Connection connection = DriverManager.getConnection(url);
                Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery(query)) {
            rows.next();
            return rows.getString(1);
        }
    }
}
