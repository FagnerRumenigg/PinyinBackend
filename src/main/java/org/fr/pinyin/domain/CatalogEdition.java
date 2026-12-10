package org.fr.pinyin.domain;

import java.util.List;

/**
 * What an external catalog knows about an edition, to be reviewed before it is saved.
 *
 * @param publisher null when not informed
 */
public record CatalogEdition(Isbn isbn, String title, List<String> authors, String publisher) {

    public CatalogEdition {
        authors = List.copyOf(authors);
    }

    public CatalogEdition creditedTo(List<String> authors) {
        return new CatalogEdition(isbn, title, authors, publisher);
    }
}
