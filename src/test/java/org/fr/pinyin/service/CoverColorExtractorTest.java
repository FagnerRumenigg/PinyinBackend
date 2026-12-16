package org.fr.pinyin.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Color;
import org.fr.pinyin.ImageFixtures;
import org.fr.pinyin.domain.CoverImage;
import org.junit.jupiter.api.Test;

class CoverColorExtractorTest {

    private final CoverColorExtractor extractor = new CoverColorExtractor();

    @Test
    void takesTheColorThatCoversMost() {
        Color color = colorOf(ImageFixtures.picture("png", new Color(20, 40, 120), Color.RED));

        assertThat(color).isEqualTo(new Color(20, 40, 120));
    }

    @Test
    void prefersTheColorOfTheDrawingToAWhiteBackground() {
        Color color = colorOf(ImageFixtures.picture("png", Color.WHITE, new Color(120, 20, 20)));

        assertThat(color).isEqualTo(new Color(120, 20, 20));
    }

    @Test
    void darkensALightColorUntilLightTextCanBeReadOnIt() {
        Color color = colorOf(ImageFixtures.picture("jpg", Color.YELLOW, Color.YELLOW));

        assertThat(color.getRed()).isLessThan(130);
        assertThat(color.getRed()).isGreaterThan(color.getBlue());
    }

    @Test
    void givesNoColorToWhatItCannotRead() {
        assertThat(extractor.extract(new CoverImage(ImageFixtures.webp()))).isEmpty();
        assertThat(extractor.extract(new CoverImage(ImageFixtures.jpeg()))).isEmpty();
    }

    private Color colorOf(byte[] picture) {
        return Color.decode(extractor.extract(new CoverImage(picture)).orElseThrow());
    }
}
