package org.fr.pinyin.client;

import java.util.Optional;
import org.fr.pinyin.domain.CatalogEdition;
import org.fr.pinyin.domain.Isbn;
import org.fr.pinyin.exception.CatalogUnavailableException;

/** An external catalog that describes editions. */
public interface CatalogProvider {

    /**
     * @return empty when the catalog does not know the ISBN
     * @throws CatalogUnavailableException when the catalog cannot be consulted
     */
    Optional<CatalogEdition> findByIsbn(Isbn isbn);
}
