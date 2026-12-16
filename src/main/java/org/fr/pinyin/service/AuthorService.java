package org.fr.pinyin.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.domain.Work;
import org.fr.pinyin.dto.AuthorSummaryResponse;
import org.fr.pinyin.dto.RegistryPageResponse;
import org.fr.pinyin.dto.RegistrySearchRequest;
import org.fr.pinyin.dto.RenameRequest;
import org.fr.pinyin.exception.NameNotFoundException;
import org.fr.pinyin.mapper.WorkMapper;
import org.fr.pinyin.repository.AuthorCredit;
import org.fr.pinyin.repository.CopyRepository;
import org.fr.pinyin.repository.WorkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The authors of the books in the library, under each way their names were written. */
@Service
public class AuthorService {

    private final CopyRepository copies;
    private final WorkRepository works;
    private final WorkMapper mapper;

    public AuthorService(CopyRepository copies, WorkRepository works, WorkMapper mapper) {
        this.copies = copies;
        this.works = works;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public RegistryPageResponse<AuthorSummaryResponse> list(RegistrySearchRequest request) {
        List<AuthorSummaryResponse> authors = creditsByName().values().stream()
                .map(credits -> new AuthorSummaryResponse(credits.getLast().author(), worksOf(credits).size()))
                .toList();
        return Registry.page(authors, AuthorSummaryResponse::name, request);
    }

    @Transactional
    public void rename(String name, RenameRequest request) {
        boolean isTaken = creditsByName().containsKey(SearchText.normalize(request.name()));
        Registry.requireConfirmedMerge(name, request.name(), isTaken, request.merge());
        changeWorksOf(name, work -> work.renameAuthor(name, request.name()));
    }

    /** The books stay, without the name. */
    @Transactional
    public void delete(String name) {
        changeWorksOf(name, work -> work.dropAuthor(name));
    }

    private void changeWorksOf(String name, Consumer<Work> change) {
        List<AuthorCredit> credits = creditsByName().get(SearchText.normalize(name));
        if (credits == null) {
            throw new NameNotFoundException(name);
        }
        List<Work> theirs = works.findAllById(worksOf(credits)).stream().map(mapper::toDomain).toList();
        theirs.forEach(work -> {
            change.accept(work);
            works.save(mapper.toEntity(work));
        });
    }

    private List<Integer> worksOf(List<AuthorCredit> credits) {
        return credits.stream().map(AuthorCredit::workId).distinct().toList();
    }

    private Map<String, List<AuthorCredit>> creditsByName() {
        return copies.findAuthorCredits().stream()
                .collect(Collectors.groupingBy(
                        credit -> SearchText.normalize(credit.author()), LinkedHashMap::new, Collectors.toList()));
    }
}
