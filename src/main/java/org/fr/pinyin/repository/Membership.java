package org.fr.pinyin.repository;

/** A copy that is in a collection. */
public record Membership(Integer copyId, Integer collectionId, String collectionName) {
}
