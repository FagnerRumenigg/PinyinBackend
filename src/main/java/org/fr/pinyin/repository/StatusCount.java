package org.fr.pinyin.repository;

import org.fr.pinyin.domain.WishStatus;

/** How many wishes are in a situation. */
public record StatusCount(WishStatus status, long total) {
}
