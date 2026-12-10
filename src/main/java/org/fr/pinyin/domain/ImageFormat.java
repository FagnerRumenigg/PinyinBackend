package org.fr.pinyin.domain;

import java.util.Arrays;
import java.util.Optional;

/** Image formats accepted for a cover, recognized by their content and not by what was declared. */
public enum ImageFormat {
    JPEG("image/jpeg", "jpg") {
        @Override
        boolean matches(byte[] content) {
            return hasAt(content, 0, 0xFF, 0xD8, 0xFF);
        }
    },
    PNG("image/png", "png") {
        @Override
        boolean matches(byte[] content) {
            return hasAt(content, 0, 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A);
        }
    },
    WEBP("image/webp", "webp") {
        @Override
        boolean matches(byte[] content) {
            return hasAt(content, 0, 'R', 'I', 'F', 'F') && hasAt(content, 8, 'W', 'E', 'B', 'P');
        }
    };

    private final String mediaType;
    private final String extension;

    ImageFormat(String mediaType, String extension) {
        this.mediaType = mediaType;
        this.extension = extension;
    }

    abstract boolean matches(byte[] content);

    public static Optional<ImageFormat> of(byte[] content) {
        return Arrays.stream(values()).filter(format -> format.matches(content)).findFirst();
    }

    public String mediaType() {
        return mediaType;
    }

    public String extension() {
        return extension;
    }

    private static boolean hasAt(byte[] content, int offset, int... signature) {
        if (content.length < offset + signature.length) {
            return false;
        }
        for (int index = 0; index < signature.length; index++) {
            if (content[offset + index] != (byte) signature[index]) {
                return false;
            }
        }
        return true;
    }
}
