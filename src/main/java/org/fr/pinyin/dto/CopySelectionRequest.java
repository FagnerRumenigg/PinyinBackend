package org.fr.pinyin.dto;

/**
 * Query parameters that say which copies can be marked, all optional.
 *
 * @param query                part of the title or a whole ISBN
 * @param collectionId         only the copies of this collection
 * @param excludedCollectionId only the copies that are not in this collection
 * @param searchAuthors        the query may also be part of the name of an author
 * @param unplaced             true for only the copies that are on no shelf
 * @param series               marks only this series, by its exact name
 * @param author               marks only this author, by their exact name
 */
public record CopySelectionRequest(
        String query,
        Integer collectionId,
        Integer excludedCollectionId,
        Boolean searchAuthors,
        Boolean unplaced,
        String series,
        String author) {

    public CopySelectionRequest {
        query = query == null ? "" : query.strip();
        searchAuthors = searchAuthors != null && searchAuthors;
        unplaced = unplaced != null && unplaced;
    }
}
