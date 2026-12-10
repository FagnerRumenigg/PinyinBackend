package org.fr.pinyin.repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;
import org.fr.pinyin.domain.CoverImage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

/** The pictures of the covers, kept in the "covers" folder beside the database. */
@Repository
public class CoverFiles {

    private static final Logger LOG = LoggerFactory.getLogger(CoverFiles.class);

    private final Path directory;

    public CoverFiles(@Value("${PINYIN_DATABASE}") Path database) {
        this.directory = database.toAbsolutePath().resolveSibling("covers");
    }

    /**
     * @return the name of the new file, never used before
     */
    public String save(CoverImage cover) {
        String name = UUID.randomUUID() + "." + cover.format().extension();
        try {
            Files.createDirectories(directory);
            Files.write(directory.resolve(name), cover.content());
        } catch (IOException failure) {
            throw new UncheckedIOException("Não foi possível salvar a capa.", failure);
        }
        return name;
    }

    /** Empty when the file is no longer there, for instance after restoring only the database. */
    public Optional<CoverImage> find(String name) {
        Path file = directory.resolve(name);
        if (Files.notExists(file)) {
            return Optional.empty();
        }
        try {
            return Optional.of(new CoverImage(Files.readAllBytes(file)));
        } catch (IOException failure) {
            throw new UncheckedIOException("Não foi possível ler a capa.", failure);
        }
    }

    /** A picture that cannot be removed only takes up space. */
    public void delete(String name) {
        try {
            Files.deleteIfExists(directory.resolve(name));
        } catch (IOException failure) {
            LOG.warn("Não foi possível remover a capa {}", name, failure);
        }
    }
}
