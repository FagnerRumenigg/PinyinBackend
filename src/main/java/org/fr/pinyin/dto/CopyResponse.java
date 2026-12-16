package org.fr.pinyin.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.fr.pinyin.domain.CopyCondition;
import org.fr.pinyin.domain.WorkType;

/**
 * @param coverId null without a picture; it changes whenever the picture changes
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
        String coverId,
        Instant createdAt,
        RemovalResponse removal,
        LoanResponse loan,
        List<CollectionNameResponse> collections,
        CopyCondition condition,
        String location,
        BigDecimal price) {
}
