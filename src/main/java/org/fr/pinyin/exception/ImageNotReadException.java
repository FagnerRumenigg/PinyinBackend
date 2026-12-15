package org.fr.pinyin.exception;

/** The service answered, but nothing useful was found in the photo. */
public class ImageNotReadException extends RuntimeException {

    public ImageNotReadException() {
        super("Não consegui ler um livro nessa foto. Tente de perto, com a capa ou o código de barras bem visíveis.");
    }
}
