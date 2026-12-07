package org.fr.pinyin.config;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

class RequiredVariablesTest {

    private final RequiredVariables requiredVariables = new RequiredVariables();

    @Test
    void acceptsFilledVariables() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("PINYIN_DATABASE", "pinyin.db")
                .withProperty("SERVER_PORT", "8092")
                .withProperty("PINYIN_API_TOKEN", "a".repeat(32));

        assertThatCode(() -> requiredVariables.verify(environment)).doesNotThrowAnyException();
    }

    @Test
    void rejectsMissingAndBlankVariables() {
        MockEnvironment environment = new MockEnvironment().withProperty("SERVER_PORT", " ");

        assertThatThrownBy(() -> requiredVariables.verify(environment))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("PINYIN_DATABASE, SERVER_PORT, PINYIN_API_TOKEN");
    }

    @Test
    void rejectsAShortToken() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("PINYIN_DATABASE", "pinyin.db")
                .withProperty("SERVER_PORT", "8092")
                .withProperty("PINYIN_API_TOKEN", "a".repeat(31));

        assertThatThrownBy(() -> requiredVariables.verify(environment))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("pelo menos 32");
    }
}
