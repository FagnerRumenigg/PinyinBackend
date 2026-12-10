package org.fr.pinyin.client;

import java.util.List;
import java.util.Optional;
import org.fr.pinyin.domain.CoverImage;
import org.fr.pinyin.domain.Isbn;

/** A source of what a catalog may lack. It is optional: when it cannot be consulted, it answers with nothing. */
public interface CatalogComplement {

    List<String> authorsOf(Isbn isbn);

    Optional<CoverImage> coverOf(Isbn isbn);

    String name();
}
