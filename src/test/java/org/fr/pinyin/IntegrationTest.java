package org.fr.pinyin;

import java.nio.file.Path;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Runs the application against a temporary database. */
@SpringBootTest
@DirtiesContext
public abstract class IntegrationTest {

    @TempDir
    static Path dataDirectory;

    @DynamicPropertySource
    static void useTemporaryDatabase(DynamicPropertyRegistry registry) {
        registry.add("PINYIN_DATABASE", () -> dataDirectory.resolve("pinyin.db").toString());
        registry.add("SERVER_PORT", () -> "0");
    }
}
