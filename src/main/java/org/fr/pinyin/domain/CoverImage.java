package org.fr.pinyin.domain;

/** The picture of a cover: a JPEG, PNG or WebP image of limited size. */
public class CoverImage {

    public static final int MAXIMUM_BYTES = 5 * 1024 * 1024;

    private final byte[] content;
    private final ImageFormat format;

    public CoverImage(byte[] content) {
        if (content.length > MAXIMUM_BYTES) {
            throw new IllegalArgumentException("A imagem deve ter no máximo 5 MB.");
        }
        this.content = content.clone();
        this.format = ImageFormat.of(content)
                .orElseThrow(() -> new IllegalArgumentException("Use uma imagem JPG, PNG ou WebP."));
    }

    public byte[] content() {
        return content.clone();
    }

    public ImageFormat format() {
        return format;
    }
}
