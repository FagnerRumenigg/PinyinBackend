package org.fr.pinyin.exception;

/** The copy exists, but what was asked does not fit the situation it is in. */
public abstract class CopyStateException extends RuntimeException {

    protected CopyStateException(String message) {
        super(message);
    }
}
