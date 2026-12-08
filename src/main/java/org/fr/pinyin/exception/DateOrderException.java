package org.fr.pinyin.exception;

/** A date that cannot come before another one already known. */
public class DateOrderException extends InvalidFieldException {

    public DateOrderException(String field, String message) {
        super(field, message);
    }
}
