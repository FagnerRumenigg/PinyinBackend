package org.fr.pinyin.exception;

public class CopyNotFoundException extends RuntimeException {

    public CopyNotFoundException(Integer id) {
        super("Exemplar " + id + " não encontrado.");
    }
}
