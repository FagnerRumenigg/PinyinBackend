package org.fr.pinyin.exception;

import org.fr.pinyin.domain.Isbn;

public class CatalogEditionNotFoundException extends RuntimeException {

    public CatalogEditionNotFoundException(Isbn isbn) {
        super("O catálogo não encontrou o ISBN " + isbn.value() + ".");
    }
}
