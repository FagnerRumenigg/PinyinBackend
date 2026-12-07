package org.fr.pinyin;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.nio.file.Path;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Runs the application against a temporary database. */
@SpringBootTest
@DirtiesContext
@Import(IntegrationTest.AuthenticatedRequests.class)
public abstract class IntegrationTest {

    private static final String TOKEN = "token-used-only-by-the-automated-tests";

    /** Sends the token on every MockMvc request that does not set its own. */
    @TestConfiguration
    static class AuthenticatedRequests {

        @Bean
        MockMvcBuilderCustomizer authorizationHeader() {
            return builder -> builder.defaultRequest(
                    get("/").header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN));
        }
    }

    @TempDir
    static Path dataDirectory;

    @DynamicPropertySource
    static void useTemporaryDatabase(DynamicPropertyRegistry registry) {
        registry.add("PINYIN_DATABASE", () -> dataDirectory.resolve("pinyin.db").toString());
        registry.add("SERVER_PORT", () -> "0");
        registry.add("PINYIN_API_TOKEN", () -> TOKEN);
    }
}
