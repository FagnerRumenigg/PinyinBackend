package org.fr.pinyin.exception;

public class CopyLentException extends CopyStateException {

    public CopyLentException(Integer id) {
        super("O exemplar " + id + " já está emprestado.");
    }
}
