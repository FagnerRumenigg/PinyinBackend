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
import org.fr.pinyin.dto.CreateCopyRequest;
import org.springframework.stereotype.Component;

@Component
public class CopyDtoMapper {

    public Copy toDomain(CreateCopyRequest request, String fallbackCoverColor, Instant createdAt) {
        Work work = new Work(request.title());
        work.classifyAs(request.type());
        work.creditTo(request.authors());

        Edition edition = new Edition(work, fallbackCoverColor);
        edition.describe(toDetails(request));

        Copy copy = new Copy(edition, createdAt);
        copy.recordAcquisition(request.acquiredOn());
        copy.annotate(request.notes());
        return copy;
    }

    public CopyResponse toResponse(Copy copy) {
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
                copy.getCreatedAt());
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

    private String isbnValue(EditionDetails details) {
        return details.isbn() == null ? null : details.isbn().value();
    }

    private EditionDetails toDetails(CreateCopyRequest request) {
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
