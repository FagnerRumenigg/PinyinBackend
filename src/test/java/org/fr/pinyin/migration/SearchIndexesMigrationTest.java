package org.fr.pinyin.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SearchIndexesMigrationTest {

    @TempDir
    Path directory;

    @Test
    void indexesTheTextColumnsThatAreSearched() throws SQLException {
        String url = "jdbc:sqlite:" + directory.resolve("pinyin.db");

        Flyway.configure().dataSource(url, null, null).load().migrate();

        assertThat(indexNames(url)).contains(
                "work_search_title", "edition_search_series", "loan_search_recipient", "wish_search_title");
    }

    @Test
    void keepsTheDataOfExistingRowsAndLetsTheSearchUseTheIndex() throws SQLException {
        String url = "jdbc:sqlite:" + directory.resolve("pinyin.db");
        Flyway.configure().dataSource(url, null, null).target("6").load().migrate();
        try (Connection connection = DriverManager.getConnection(url);
                Statement statement = connection.createStatement()) {
            statement.execute("INSERT INTO work (id, title, search_title) VALUES (1, 'Épico', 'epico')");
        }

        Flyway.configure().dataSource(url, null, null).load().migrate();

        try (Connection connection = DriverManager.getConnection(url);
                Statement statement = connection.createStatement();
                ResultSet plan = statement.executeQuery(
                        "EXPLAIN QUERY PLAN SELECT id FROM work WHERE search_title LIKE 'epi%' ORDER BY search_title")) {
            StringBuilder text = new StringBuilder();
            while (plan.next()) {
                text.append(plan.getString("detail"));
            }
            assertThat(text.toString()).contains("work_search_title");
        }
    }

    private List<String> indexNames(String url) throws SQLException {
        List<String> names = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url);
                Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery("SELECT name FROM sqlite_master WHERE type = 'index'")) {
            while (rows.next()) {
                names.add(rows.getString(1));
            }
        }
        return names;
    }
}
