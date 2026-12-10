package org.fr.pinyin.exception;

/** The wish exists, but what was asked does not fit the situation it is in. */
public class WishStateException extends RuntimeException {

    public WishStateException(String message) {
        super(message);
    }
}
