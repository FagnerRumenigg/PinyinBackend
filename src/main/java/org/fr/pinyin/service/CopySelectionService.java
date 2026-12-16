package org.fr.pinyin.service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.dto.CopySelectionRequest;
import org.fr.pinyin.dto.CopySelectionResponse;
import org.fr.pinyin.dto.SelectionGroupResponse;
import org.fr.pinyin.repository.AuthorCredit;
import org.fr.pinyin.repository.CopyMark;
import org.fr.pinyin.repository.CopyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Counts and identifies the copies that can be marked at once, without loading them. */
@Service
public class CopySelectionService {

    private static final Comparator<SelectionGroupResponse> BY_NAME = Comparator
            .comparing((SelectionGroupResponse group) -> SearchText.normalize(group.name()))
            .thenComparing(SelectionGroupResponse::name);

    private final CopyRepository repository;
    private final CopyTextSearch textSearch;

    public CopySelectionService(CopyRepository repository, CopyTextSearch textSearch) {
        this.repository = repository;
        this.textSearch = textSearch;
    }

    @Transactional(readOnly = true)
    public CopySelectionResponse summarize(CopySelectionRequest request) {
        List<CopyMark> marks = marks(request);
        Map<Integer, List<String>> authors = authorsByWork();
        return new CopySelectionResponse(
                marks.size(),
                groups(marks, mark -> mark.series() == null ? List.of() : List.of(mark.seriesLabel())),
                groups(marks, mark -> authors.getOrDefault(mark.workId(), List.of())));
    }

    /** In the order they would stand on a shelf: series by series, volume by volume. */
    @Transactional(readOnly = true)
    public List<Integer> identify(CopySelectionRequest request) {
        Map<Integer, List<String>> authors = authorsByWork();
        return marks(request).stream()
                .filter(mark -> request.series() == null || request.series().equals(mark.seriesLabel()))
                .filter(mark -> request.author() == null
                        || authors.getOrDefault(mark.workId(), List.of()).contains(request.author()))
                .map(CopyMark::copyId)
                .toList();
    }

    private List<CopyMark> marks(CopySelectionRequest request) {
        TextMatch text = textSearch.match(request.query(), request.searchAuthors());
        return repository.findMarks(
                text.titlePattern(),
                text.isbn(),
                text.authorWorkIds(),
                request.collectionId(),
                request.excludedCollectionId(),
                null,
                request.unplaced());
    }

    private Map<Integer, List<String>> authorsByWork() {
        return repository.findAuthorCredits().stream()
                .collect(Collectors.groupingBy(
                        AuthorCredit::workId,
                        Collectors.mapping(AuthorCredit::author, Collectors.toList())));
    }

    /** A copy may count in more than one group, as with two authors. */
    private List<SelectionGroupResponse> groups(
            List<CopyMark> marks, Function<CopyMark, List<String>> namesOf) {
        Map<String, Integer> counts = new HashMap<>();
        marks.forEach(mark -> namesOf.apply(mark).stream()
                .distinct()
                .forEach(name -> counts.merge(name, 1, Integer::sum)));
        return counts.entrySet().stream()
                .map(count -> new SelectionGroupResponse(count.getKey(), count.getValue()))
                .sorted(BY_NAME)
                .toList();
    }
}
