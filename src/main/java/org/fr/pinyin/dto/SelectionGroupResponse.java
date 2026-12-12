package org.fr.pinyin.dto;

/** A series or an author, with how many of the copies are of it. */
public record SelectionGroupResponse(String name, int count) {
}
