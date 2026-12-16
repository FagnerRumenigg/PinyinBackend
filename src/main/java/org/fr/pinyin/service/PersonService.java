package org.fr.pinyin.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.dto.PersonSummaryResponse;
import org.fr.pinyin.dto.RegistryPageResponse;
import org.fr.pinyin.dto.RegistrySearchRequest;
import org.fr.pinyin.dto.RenameRequest;
import org.fr.pinyin.entity.LoanEntity;
import org.fr.pinyin.exception.NameNotFoundException;
import org.fr.pinyin.exception.RegistryConflictException;
import org.fr.pinyin.repository.LoanRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The people copies were lent to, known only by the loans. */
@Service
public class PersonService {

    private final LoanRepository loans;

    public PersonService(LoanRepository loans) {
        this.loans = loans;
    }

    @Transactional(readOnly = true)
    public RegistryPageResponse<PersonSummaryResponse> list(RegistrySearchRequest request) {
        Map<String, List<LoanEntity>> byPerson = loans.findAll(Sort.by("id")).stream()
                .collect(Collectors.groupingBy(
                        LoanEntity::getSearchRecipient, LinkedHashMap::new, Collectors.toList()));
        List<PersonSummaryResponse> people = byPerson.values().stream().map(this::summarize).toList();
        return Registry.page(people, PersonSummaryResponse::name, request);
    }

    @Transactional
    public void rename(String name, RenameRequest request) {
        List<LoanEntity> theirs = loansOf(name);
        String target = SearchText.normalize(request.name());
        boolean isTaken = !loans.findBySearchRecipient(target).isEmpty();
        Registry.requireConfirmedMerge(name, request.name(), isTaken, request.merge());
        theirs.forEach(loan -> {
            loan.setRecipient(request.name());
            loan.setSearchRecipient(target);
        });
    }

    /** Erases their loan history; not while they still have a copy. */
    @Transactional
    public void delete(String name) {
        List<LoanEntity> theirs = loansOf(name);
        if (theirs.stream().anyMatch(this::isOpen)) {
            throw RegistryConflictException.openLoan(summarize(theirs).name());
        }
        loans.deleteAll(theirs);
    }

    private List<LoanEntity> loansOf(String name) {
        List<LoanEntity> theirs = loans.findBySearchRecipient(SearchText.normalize(name));
        if (theirs.isEmpty()) {
            throw new NameNotFoundException(name);
        }
        return theirs;
    }

    /** With the name as it was last written. */
    private PersonSummaryResponse summarize(List<LoanEntity> theirs) {
        int open = (int) theirs.stream().filter(this::isOpen).count();
        return new PersonSummaryResponse(theirs.getLast().getRecipient(), theirs.size(), open);
    }

    private boolean isOpen(LoanEntity loan) {
        return loan.getClosedOn() == null;
    }
}
