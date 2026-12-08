package org.fr.pinyin.config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Clock;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Copies of the database, kept in the "backups" folder beside it. */
@Component
class DatabaseBackup {

    static final int COPIES_KEPT = 3;

    private static final Logger LOG = LoggerFactory.getLogger(DatabaseBackup.class);
    /** The date comes first, so that the order of the names is the order of the copies. */
    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS").withZone(ZoneOffset.UTC);

    private final Path directory;
    private final Clock clock;

    DatabaseBackup(@Value("${PINYIN_DATABASE}") Path database, Clock clock) {
        this.directory = database.toAbsolutePath().resolveSibling("backups");
        this.clock = clock;
    }

    void create(DataSource database, String schemaVersion) {
        Path copy = directory.resolve("pinyin-%s-v%s.db".formatted(TIMESTAMP.format(clock.instant()), schemaVersion));
        try {
            Files.createDirectories(directory);
            copy(database, copy);
        } catch (IOException | SQLException failure) {
            throw new IllegalStateException("Não foi possível copiar o banco antes de atualizá-lo.", failure);
        }
        LOG.info("Cópia de segurança do banco criada em {}", copy);
        removeOldCopies();
    }

    /** VACUUM INTO writes a consistent copy in a single file, even with data still in the WAL. */
    private void copy(DataSource database, Path destination) throws SQLException {
        try (Connection connection = database.getConnection();
                PreparedStatement statement = connection.prepareStatement("VACUUM INTO ?")) {
            statement.setString(1, destination.toString());
            statement.execute();
        }
    }

    private void removeOldCopies() {
        copies().stream().skip(COPIES_KEPT).forEach(this::remove);
    }

    /** The newest copy comes first. */
    private List<Path> copies() {
        try (Stream<Path> files = Files.list(directory)) {
            return files.filter(file -> file.getFileName().toString().matches("pinyin-.+\\.db"))
                    .sorted(Comparator.reverseOrder())
                    .toList();
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    /** An old copy that cannot be removed is not a reason to stop the application. */
    private void remove(Path copy) {
        try {
            Files.delete(copy);
        } catch (IOException failure) {
            LOG.warn("Não foi possível remover a cópia antiga {}", copy, failure);
        }
    }
}
