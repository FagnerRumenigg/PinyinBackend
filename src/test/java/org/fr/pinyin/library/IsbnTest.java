package org.fr.pinyin.library;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class IsbnTest {

    @Test
    void removesSeparators() {
        assertThat(new Isbn("978-85-95084-74 2").value()).isEqualTo("9788595084742");
        assertThat(new Isbn("85-359-0277-x").value()).isEqualTo("853590277X");
    }

    @Test
    void rejectsOtherLengthsAndLetters() {
        assertThatIllegalArgumentException().isThrownBy(() -> new Isbn("123"));
        assertThatIllegalArgumentException().isThrownBy(() -> new Isbn("97885950847AB"));
    }
}
