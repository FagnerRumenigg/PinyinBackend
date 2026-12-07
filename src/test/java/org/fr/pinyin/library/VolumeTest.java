package org.fr.pinyin.library;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class VolumeTest {

    @Test
    void distinguishesUnknownSingleAndNumbered() {
        assertThat(Volume.unknown().isUnknown()).isTrue();
        assertThat(Volume.single().isSingle()).isTrue();
        assertThat(Volume.numbered(3).number()).isEqualTo(3);
    }

    @Test
    void rejectsInvalidNumbers() {
        assertThatIllegalArgumentException().isThrownBy(() -> Volume.numbered(0));
        assertThatIllegalArgumentException().isThrownBy(() -> new Volume(-1));
    }
}
