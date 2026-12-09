package org.fr.pinyin.exception;

public class CollectionNotFoundException extends RuntimeException {

    public CollectionNotFoundException(Integer id) {
        super("Coleção " + id + " não encontrada.");
    }
}
