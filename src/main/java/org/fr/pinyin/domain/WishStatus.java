package org.fr.pinyin.domain;

public enum WishStatus {
    PENDING,
    /** Acquired: there is a copy of it in the library. */
    FULFILLED,
    ABANDONED
}
