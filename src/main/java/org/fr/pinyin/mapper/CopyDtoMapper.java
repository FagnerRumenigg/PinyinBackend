package org.fr.pinyin.mapper;

import java.time.Instant;
import org.fr.pinyin.domain.Copy;
import org.fr.pinyin.domain.Edition;
import org.fr.pinyin.domain.EditionDetails;
import org.fr.pinyin.domain.Isbn;
import org.fr.pinyin.domain.Volume;
import org.fr.pinyin.domain.Work;
import org.fr.pinyin.dto.CopyResponse;
import org.fr.pinyin.dto.CopySummaryResponse;
import org.fr.pinyin.dto.CopyRequest;
import org.fr.pinyin.dto.LoanResponse;
import org.fr.pinyin.dto.RemovalResponse;
import org.fr.pinyin.dto.SeriesResponse;
import org.springframework.stereotype.Component;

@Component
public class CopyDtoMapper {

    public Copy toDomain(CopyRequest request, String fallbackCoverColor, Instant createdAt) {
        Edition edition = new Edition(new Work(request.title()), fallbackCoverColor);
        Copy copy = new Copy(edition, createdAt);
        apply(request, copy);
        return copy;
    }

    /** Replaces the editable information of the copy with the one in the request. */
    public void apply(CopyRequest request, Copy copy) {
        Edition edition = copy.getEdition();
        Work work = edition.getWork();
        work.rename(request.title());
        work.classifyAs(request.type());
        work.creditTo(request.authors());
        edition.describe(toDetails(request));
        copy.recordAcquisition(request.acquiredOn());
        copy.annotate(request.notes());
    }

    /** A copy that is in the collection and not lent. */
    public CopyResponse toResponse(Copy copy) {
        return toResponse(copy, null, null);
    }

    public CopyResponse toResponse(Copy copy, RemovalResponse removal, LoanResponse loan) {
        Edition edition = copy.getEdition();
        Work work = edition.getWork();
        EditionDetails details = edition.getDetails();
        return new CopyResponse(
                copy.getId(),
                work.getTitle(),
                work.getType(),
                work.getAuthors(),
                details.publisher(),
                details.language(),
                details.format(),
                isbnValue(details),
                details.series(),
                details.volume().number(),
                copy.getAcquiredOn(),
                copy.getNotes(),
                edition.getFallbackCoverColor(),
                copy.getCreatedAt(),
                removal,
                loan);
    }

    public CopySummaryResponse toSummary(Copy copy) {
        Edition edition = copy.getEdition();
        Work work = edition.getWork();
        EditionDetails details = edition.getDetails();
        return new CopySummaryResponse(
                copy.getId(),
                work.getTitle(),
                work.getType(),
                work.getAuthors(),
                details.series(),
                details.volume().number(),
                isbnValue(details),
                edition.getFallbackCoverColor());
    }

    public SeriesResponse toSeries(Copy copy) {
        Edition edition = copy.getEdition();
        Work work = edition.getWork();
        EditionDetails details = edition.getDetails();
        return new SeriesResponse(
                details.series(),
                work.getAuthors(),
                work.getType(),
                details.publisher(),
                details.language(),
                details.format());
    }

    private String isbnValue(EditionDetails details) {
        return details.isbn() == null ? null : details.isbn().value();
    }

    private EditionDetails toDetails(CopyRequest request) {
        Isbn isbn = request.isbn() == null ? null : new Isbn(request.isbn());
        return new EditionDetails(
                request.publisher(),
                request.language(),
                request.format(),
                isbn,
                request.series(),
                new Volume(request.volume()));
    }
}
