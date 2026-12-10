package org.fr.pinyin.exception;

public class CoverNotFoundException extends RuntimeException {

    public CoverNotFoundException(Integer copyId) {
        super("O exemplar " + copyId + " não tem capa.");
    }
}
