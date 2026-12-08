package org.fr.pinyin.service;

import java.time.LocalDate;
import java.util.List;
import org.fr.pinyin.domain.Loan;
import org.fr.pinyin.domain.LoanOutcome;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.dto.LoanRequest;
import org.fr.pinyin.dto.LoanResponse;
import org.fr.pinyin.entity.CopyEntity;
import org.fr.pinyin.entity.LoanEntity;
import org.fr.pinyin.exception.CopyLentException;
import org.fr.pinyin.exception.CopyNotFoundException;
import org.fr.pinyin.exception.CopyRemovedException;
import org.fr.pinyin.exception.InvalidFieldException;
import org.fr.pinyin.mapper.LoanDtoMapper;
import org.fr.pinyin.mapper.LoanMapper;
import org.fr.pinyin.repository.CopyRemovalRepository;
import org.fr.pinyin.repository.CopyRepository;
import org.fr.pinyin.repository.LoanRepository;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Lending copies and getting them back. */
@Service
public class LoanService {

    private static final Limit SUGGESTIONS = Limit.of(5);

    private final CopyRepository copies;
    private final CopyRemovalRepository removals;
    private final LoanRepository loans;
    private final LoanMapper mapper;
    private final LoanDtoMapper dtoMapper;

    public LoanService(CopyRepository copies, CopyRemovalRepository removals, LoanRepository loans,
            LoanMapper mapper, LoanDtoMapper dtoMapper) {
        this.copies = copies;
        this.removals = removals;
        this.loans = loans;
        this.mapper = mapper;
        this.dtoMapper = dtoMapper;
    }

    @Transactional
    public LoanResponse lend(Integer copyId, LoanRequest request) {
        CopyEntity copy = loadCopy(copyId);
        if (removals.existsByCopyIdAndRestoredAtIsNull(copyId)) {
            throw new CopyRemovedException(copyId);
        }
        if (loans.existsByCopyIdAndClosedOnIsNull(copyId)) {
            throw new CopyLentException(copyId);
        }
        Loan loan = dtoMapper.toDomain(request);
        loans.save(mapper.toEntity(loan, copy));
        return dtoMapper.toResponse(loan);
    }

    /**
     * Closes the loan of a copy that is leaving the collection, if there is one.
     *
     * @param outcome required when the copy is lent: what really happened to it
     */
    @Transactional
    public void closeForRemoval(Integer copyId, LoanOutcome outcome, LocalDate removedOn) {
        loans.findByCopyIdAndClosedOnIsNull(copyId).ifPresent(entity -> {
            if (outcome == null) {
                throw new InvalidFieldException(
                        "loanOutcome", "Informe se o exemplar emprestado foi devolvido.");
            }
            close(entity, outcome, removedOn, null, "removedOn");
        });
    }

    @Transactional(readOnly = true)
    public List<String> suggestRecipients(String query) {
        return loans.findRecipients(LikePattern.containing(SearchText.normalize(query)), SUGGESTIONS);
    }

    private Loan close(LoanEntity entity, LoanOutcome outcome, LocalDate date, String note, String dateField) {
        Loan loan = mapper.toDomain(entity);
        loan.close(outcome, date, note, dateField);
        loans.save(mapper.toEntity(loan, entity.getCopy()));
        return loan;
    }

    private CopyEntity loadCopy(Integer id) {
        return copies.findById(id).orElseThrow(() -> new CopyNotFoundException(id));
    }
}
