package org.fr.pinyin.exception;

public class ShelfRowNotFoundException extends RuntimeException {

    public ShelfRowNotFoundException(Integer id) {
        super("Prateleira " + id + " não encontrada.");
    }
}
