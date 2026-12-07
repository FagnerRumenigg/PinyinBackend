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
                .withProperty("SERVER_PORT", "8092");

        assertThatCode(() -> requiredVariables.verify(environment)).doesNotThrowAnyException();
    }

    @Test
    void rejectsMissingAndBlankVariables() {
        MockEnvironment environment = new MockEnvironment().withProperty("SERVER_PORT", " ");

        assertThatThrownBy(() -> requiredVariables.verify(environment))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("PINYIN_DATABASE, SERVER_PORT");
    }
}
