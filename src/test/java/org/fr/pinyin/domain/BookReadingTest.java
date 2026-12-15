package org.fr.pinyin.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class BookReadingTest {

    @Test
    void stripsTheTextsAndDropsTheBlankOnes() {
        BookReading reading = new BookReading("  O iluminado ", Arrays.asList(" Stephen King ", "", null, "Stephen King"),
                "   ", null, null);

        assertThat(reading.title()).isEqualTo("O iluminado");
        assertThat(reading.authors()).containsExactly("Stephen King");
        assertThat(reading.publisher()).isNull();
    }

    @Test
    void cutsTextsThatAreTooLong() {
        BookReading reading = new BookReading("a".repeat(500), List.of(), null, null, null);

        assertThat(reading.title()).hasSize(BookReading.MAXIMUM_TEXT_LENGTH);
    }

    @Test
    void keepsOnlyAnIsbnThatLooksLikeOne() {
        assertThat(new BookReading("T", List.of(), null, "978-85-8105-048-5", null).isbn())
                .isEqualTo("9788581050485");
        assertThat(new BookReading("T", List.of(), null, "ISBN não visível", null).isbn()).isNull();
    }

    @Test
    void readsOnlyPlainNumbersAsVolume() {
        assertThat(BookReading.volumeOf(" 12 ")).isEqualTo(12);
        assertThat(BookReading.volumeOf("vol. 3")).isNull();
        assertThat(BookReading.volumeOf("")).isNull();
        assertThat(BookReading.volumeOf(null)).isNull();
        assertThat(new BookReading("T", List.of(), null, null, -1).volume()).isNull();
    }

    @Test
    void isEmptyWhenNothingUsefulWasRead() {
        assertThat(new BookReading("", List.of(), "", "", null).isEmpty()).isTrue();
        assertThat(new BookReading("", List.of(), "", "", 3).isEmpty()).isTrue();
        assertThat(new BookReading("T", List.of(), null, null, null).isEmpty()).isFalse();
    }
}
