package org.fr.pinyin.mapper;

import java.time.Instant;
import java.util.List;
import org.fr.pinyin.domain.Copy;
import org.fr.pinyin.domain.Edition;
import org.fr.pinyin.domain.EditionDetails;
import org.fr.pinyin.domain.Isbn;
import org.fr.pinyin.domain.Volume;
import org.fr.pinyin.domain.Work;
import org.fr.pinyin.dto.CollectionNameResponse;
import org.fr.pinyin.dto.CopyResponse;
import org.fr.pinyin.dto.CopySummaryResponse;
import org.fr.pinyin.dto.CopyRequest;
import org.fr.pinyin.dto.ListedCopyResponse;
import org.fr.pinyin.dto.ShelfCopyResponse;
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
        copy.boughtAt(request.purchasePlace());
        copy.recordPrice(request.price());
    }

    public CopyResponse toResponse(Copy copy, RemovalResponse removal, LoanResponse loan,
            List<CollectionNameResponse> collections) {
        Edition edition = copy.getEdition();
        Work work = edition.getWork();
        EditionDetails details = edition.getDetails();
        return new CopyResponse(
                copy.getId(),
                work.getTitle(),
                work.getType(),
                work.getAuthors(),
                details.publisher(),
                isbnValue(details),
                details.series(),
                details.editionName(),
                details.volume().number(),
                copy.getAcquiredOn(),
                copy.getNotes(),
                edition.getColor(),
                edition.getCoverPath(),
                copy.getCreatedAt(),
                removal,
                loan,
                collections,
                copy.getPurchasePlace(),
                copy.getPrice(),
                details.pages());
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
                details.editionName(),
                details.volume().number(),
                isbnValue(details),
                edition.getColor(),
                edition.getCoverPath());
    }

    public ShelfCopyResponse toShelved(Copy copy, boolean lent, boolean startsPile) {
        CopySummaryResponse summary = toSummary(copy);
        return new ShelfCopyResponse(
                summary.id(),
                summary.title(),
                summary.type(),
                summary.authors(),
                summary.series(),
                summary.editionName(),
                summary.volume(),
                summary.isbn(),
                summary.fallbackCoverColor(),
                summary.coverId(),
                lent,
                startsPile);
    }

    public ListedCopyResponse toListed(Copy copy, boolean lent, List<CollectionNameResponse> collections) {
        CopySummaryResponse summary = toSummary(copy);
        return new ListedCopyResponse(
                summary.id(),
                summary.title(),
                summary.type(),
                summary.authors(),
                summary.series(),
                summary.editionName(),
                summary.volume(),
                summary.isbn(),
                summary.fallbackCoverColor(),
                summary.coverId(),
                lent,
                collections);
    }

    public SeriesResponse toSeries(Copy copy) {
        Edition edition = copy.getEdition();
        Work work = edition.getWork();
        EditionDetails details = edition.getDetails();
        return new SeriesResponse(
                details.series(),
                details.editionName(),
                work.getAuthors(),
                work.getType(),
                details.publisher());
    }

    private String isbnValue(EditionDetails details) {
        return details.isbn() == null ? null : details.isbn().value();
    }

    private EditionDetails toDetails(CopyRequest request) {
        Isbn isbn = request.isbn() == null ? null : new Isbn(request.isbn());
        return new EditionDetails(
                request.publisher(),
                isbn,
                request.series(),
                request.editionName(),
                new Volume(request.volume()),
                request.pages());
    }
}
