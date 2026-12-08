package org.fr.pinyin.exception;

public class CopyNotLentException extends CopyStateException {

    public CopyNotLentException(Integer id) {
        super("O exemplar " + id + " não está emprestado.");
    }
}
