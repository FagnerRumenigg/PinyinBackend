package db.migration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.fr.pinyin.domain.SearchText;

/** Written in Java because SQLite cannot remove accents from the existing rows. */
public class V2__add_search_columns extends BaseJavaMigration {

    @Override
    public void migrate(Context context) throws SQLException {
        Connection connection = context.getConnection();
        addColumn(connection, "ALTER TABLE work ADD COLUMN search_title TEXT NOT NULL DEFAULT ''");
        addColumn(connection, "ALTER TABLE edition ADD COLUMN search_series TEXT");
        fill(connection, "SELECT id, title FROM work", "UPDATE work SET search_title = ? WHERE id = ?");
        fill(connection, "SELECT id, series FROM edition WHERE series IS NOT NULL",
                "UPDATE edition SET search_series = ? WHERE id = ?");
    }

    private void addColumn(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private void fill(Connection connection, String select, String update) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery(select);
                PreparedStatement change = connection.prepareStatement(update)) {
            while (rows.next()) {
                change.setString(1, SearchText.normalize(rows.getString(2)));
                change.setInt(2, rows.getInt(1));
                change.executeUpdate();
            }
        }
    }
}
