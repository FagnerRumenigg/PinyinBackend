package org.fr.pinyin.exception;

public class CustomToneNotFoundException extends RuntimeException {

    public CustomToneNotFoundException(Integer id) {
        super("Tom " + id + " não encontrado.");
    }
}
