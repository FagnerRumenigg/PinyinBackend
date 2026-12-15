package org.fr.pinyin.exception;

/** The AI service did not answer, which is different from not finding a book in the photo. */
public class ImageReadingUnavailableException extends RuntimeException {

    public ImageReadingUnavailableException(Throwable cause) {
        super("Não foi possível ler a foto agora. Tente de novo ou cadastre manualmente.", cause);
    }
}
