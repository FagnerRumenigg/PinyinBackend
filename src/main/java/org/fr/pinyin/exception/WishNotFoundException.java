package org.fr.pinyin.exception;

public class WishNotFoundException extends RuntimeException {

    public WishNotFoundException(Integer id) {
        super("Desejo " + id + " não encontrado.");
    }
}
