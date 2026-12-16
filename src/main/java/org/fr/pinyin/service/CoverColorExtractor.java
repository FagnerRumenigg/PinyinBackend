package org.fr.pinyin.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Optional;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import org.fr.pinyin.domain.CoverImage;
import org.springframework.stereotype.Component;

/**
 * Takes the predominant color of the picture of a cover, darkened until light text can be read on it.
 * Java does not read WebP, so for those pictures there is no color.
 */
@Component
public class CoverColorExtractor {

    private static final int SAMPLE_SIZE = 100;
    /** Each channel is split in 2^3 ranges, which groups the shades of the same color. */
    private static final int CHANNEL_SHIFT = 5;
    private static final int BUCKETS = 1 << 9;
    /** Keeps a white or black background from winning over the color of the drawing. */
    private static final double GRAY_WEIGHT = 0.15;
    private static final double MINIMUM_CONTRAST_WITH_WHITE = 6.0;
    private static final double DARKENING_STEP = 0.92;

    public Optional<String> extract(CoverImage cover) {
        return read(cover.content()).map(image -> toHex(readableOnLightText(predominant(image))));
    }

    /** Reads only as many pixels as needed, so that a huge picture does not fill the memory. */
    private Optional<BufferedImage> read(byte[] content) {
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(content))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                return Optional.empty();
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input);
                ImageReadParam param = reader.getDefaultReadParam();
                int step = Math.max(1, Math.max(reader.getWidth(0), reader.getHeight(0)) / SAMPLE_SIZE);
                param.setSourceSubsampling(step, step, 0, 0);
                return Optional.of(reader.read(0, param));
            } finally {
                reader.dispose();
            }
        } catch (IOException | RuntimeException unreadable) {
            // A damaged picture is still kept as a cover; it only has no color of its own
            return Optional.empty();
        }
    }

    private int[] predominant(BufferedImage image) {
        double[] weights = new double[BUCKETS];
        long[][] sums = new long[BUCKETS][3];
        int[] counts = new int[BUCKETS];
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int pixel = image.getRGB(x, y);
                int red = (pixel >> 16) & 0xFF;
                int green = (pixel >> 8) & 0xFF;
                int blue = pixel & 0xFF;
                int bucket = ((red >> CHANNEL_SHIFT) << 6)
                        | ((green >> CHANNEL_SHIFT) << 3)
                        | (blue >> CHANNEL_SHIFT);
                weights[bucket] += GRAY_WEIGHT + saturation(red, green, blue);
                sums[bucket][0] += red;
                sums[bucket][1] += green;
                sums[bucket][2] += blue;
                counts[bucket]++;
            }
        }
        int best = 0;
        for (int bucket = 1; bucket < BUCKETS; bucket++) {
            if (weights[bucket] > weights[best]) {
                best = bucket;
            }
        }
        return new int[] {
            (int) (sums[best][0] / counts[best]),
            (int) (sums[best][1] / counts[best]),
            (int) (sums[best][2] / counts[best])
        };
    }

    private double saturation(int red, int green, int blue) {
        int highest = Math.max(red, Math.max(green, blue));
        int lowest = Math.min(red, Math.min(green, blue));
        return highest == 0 ? 0 : (double) (highest - lowest) / highest;
    }

    private int[] readableOnLightText(int[] color) {
        int[] darkened = color;
        while (contrastWithWhite(darkened) < MINIMUM_CONTRAST_WITH_WHITE) {
            darkened = new int[] {
                (int) (darkened[0] * DARKENING_STEP),
                (int) (darkened[1] * DARKENING_STEP),
                (int) (darkened[2] * DARKENING_STEP)
            };
        }
        return darkened;
    }

    /** As defined by the web accessibility guidelines. */
    private double contrastWithWhite(int[] color) {
        double luminance = 0.2126 * linear(color[0]) + 0.7152 * linear(color[1]) + 0.0722 * linear(color[2]);
        return 1.05 / (luminance + 0.05);
    }

    private double linear(int channel) {
        double value = channel / 255.0;
        return value <= 0.04045 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
    }

    private String toHex(int[] color) {
        return String.format("#%02X%02X%02X", color[0], color[1], color[2]);
    }
}
