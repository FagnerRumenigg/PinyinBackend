package org.fr.pinyin.client;

import java.util.List;
import java.util.Optional;
import org.fr.pinyin.domain.CoverImage;
import org.fr.pinyin.exception.CatalogUnavailableException;

/** An external catalog that can be searched by title. */
public interface TitleCatalog {

    /**
     * @return the best matches, possibly none
     * @throws CatalogUnavailableException when the catalog cannot be consulted
     */
    List<CatalogMatch> searchByTitle(String title);

    /** Optional, like any cover: empty when there is none or it cannot be downloaded. */
    Optional<CoverImage> coverOf(CatalogMatch match);

    String name();
}
