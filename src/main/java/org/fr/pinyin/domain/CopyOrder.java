package org.fr.pinyin.domain;

/** Orders in which the collection can be listed. */
public enum CopyOrder {
    /** Volumes of a series stay together, ordered by number. */
    SHELF,
    TITLE,
    TITLE_DESC,
    /** Last registered first. */
    NEWEST
}
