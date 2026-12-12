package org.fr.pinyin.exception;

public class ShelfNotFoundException extends RuntimeException {

    public ShelfNotFoundException(Integer id) {
        super("Estante " + id + " não encontrada.");
    }
}
