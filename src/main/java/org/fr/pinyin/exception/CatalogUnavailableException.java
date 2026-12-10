package org.fr.pinyin.exception;

/** The external catalog did not answer, which is different from not knowing the edition. */
public class CatalogUnavailableException extends RuntimeException {

    public CatalogUnavailableException(Throwable cause) {
        super("O catálogo está indisponível. Tente de novo ou cadastre manualmente.", cause);
    }
}
