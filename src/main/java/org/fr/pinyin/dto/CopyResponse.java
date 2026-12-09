package org.fr.pinyin.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.fr.pinyin.domain.WorkType;

/**
 * @param removal null while the copy is in the collection
 * @param loan    the open loan, null while the copy is not lent
 */
public record CopyResponse(
        Integer id,
        String title,
        WorkType type,
        List<String> authors,
        String publisher,
        String language,
        String format,
        String isbn,
        String series,
        Integer volume,
        LocalDate acquiredOn,
        String notes,
        String fallbackCoverColor,
        Instant createdAt,
        RemovalResponse removal,
        LoanResponse loan,
        List<CollectionNameResponse> collections) {
}
