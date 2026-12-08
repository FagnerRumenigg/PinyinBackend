package org.fr.pinyin.exception;

public class CopyRemovedException extends CopyStateException {

    public CopyRemovedException(Integer id) {
        super("O exemplar " + id + " não está mais no acervo.");
    }
}
