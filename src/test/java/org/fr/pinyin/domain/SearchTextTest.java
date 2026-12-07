package org.fr.pinyin.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SearchTextTest {

    @Test
    void removesAccentsAndCase() {
        assertThat(SearchText.normalize("  O Épico de GILGAMÉS, ação ")).isEqualTo("o epico de gilgames, acao");
    }

    @Test
    void keepsMissingTextMissing() {
        assertThat(SearchText.normalize(null)).isNull();
    }
}
