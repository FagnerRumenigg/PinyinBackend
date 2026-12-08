package org.fr.pinyin.exception;

public class CopyNotRemovedException extends CopyStateException {

    public CopyNotRemovedException(Integer id) {
        super("O exemplar " + id + " já está no acervo.");
    }
}
