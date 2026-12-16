package org.fr.pinyin.exception;

public class NameNotFoundException extends RuntimeException {

    public NameNotFoundException(String name) {
        super("“" + name + "” não encontrado.");
    }
}
