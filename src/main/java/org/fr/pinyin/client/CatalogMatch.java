package org.fr.pinyin.client;

import org.fr.pinyin.domain.CatalogEdition;

/**
 * An edition found by title.
 *
 * @param coverNumber how the catalog identifies its cover, null when it has none
 */
public record CatalogMatch(CatalogEdition edition, Long coverNumber) {
}
