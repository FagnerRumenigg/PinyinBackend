package org.fr.pinyin.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.fr.pinyin.domain.Loan;
import org.fr.pinyin.domain.LoanOutcome;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.dto.LoanHistorySearchRequest;
import org.fr.pinyin.dto.LoanPageResponse;
import org.fr.pinyin.dto.LoanRequest;
import org.fr.pinyin.dto.LoanResponse;
import org.fr.pinyin.dto.LoanedCopyResponse;
import org.fr.pinyin.dto.OpenLoanSearchRequest;
import org.fr.pinyin.dto.ReturnRequest;
import org.fr.pinyin.entity.CopyEntity;
import org.fr.pinyin.entity.LoanEntity;
import org.fr.pinyin.exception.CopyLentException;
import org.fr.pinyin.exception.CopyNotFoundException;
import org.fr.pinyin.exception.CopyNotLentException;
import org.fr.pinyin.exception.CopyRemovedException;
import org.fr.pinyin.exception.InvalidFieldException;
import org.fr.pinyin.mapper.CopyDtoMapper;
import org.fr.pinyin.mapper.CopyMapper;
import org.fr.pinyin.mapper.LoanDtoMapper;
import org.fr.pinyin.mapper.LoanMapper;
import org.fr.pinyin.repository.CopyRemovalRepository;
import org.fr.pinyin.repository.CopyRepository;
import org.fr.pinyin.repository.LoanRepository;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
    private final CopyMapper copyMapper;
    private final CopyDtoMapper copyDtoMapper;
    private final Clock clock;

    public LoanService(CopyRepository copies, CopyRemovalRepository removals, LoanRepository loans,
            LoanMapper mapper, LoanDtoMapper dtoMapper, CopyMapper copyMapper, CopyDtoMapper copyDtoMapper,
            Clock clock) {
        this.copies = copies;
        this.removals = removals;
        this.loans = loans;
        this.mapper = mapper;
        this.dtoMapper = dtoMapper;
        this.copyMapper = copyMapper;
        this.copyDtoMapper = copyDtoMapper;
        this.clock = clock;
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

    @Transactional
    public LoanResponse giveBack(Integer copyId, ReturnRequest request) {
        loadCopy(copyId);
        LoanEntity entity = loans.findByCopyIdAndClosedOnIsNull(copyId)
                .orElseThrow(() -> new CopyNotLentException(copyId));
        Loan loan = close(entity, LoanOutcome.RETURNED, request.returnedOn(), request.note(), "returnedOn");
        return dtoMapper.toResponse(loan);
    }

    @Transactional(readOnly = true)
    public LoanPageResponse searchOpen(OpenLoanSearchRequest request) {
        String status = request.status() == null ? null : request.status().name();
        Page<LoanEntity> page = loans.searchOpen(
                pattern(request.query()), status, LocalDate.now(clock),
                PageRequest.of(request.page(), request.size()));
        return toPageResponse(page);
    }

    @Transactional(readOnly = true)
    public LoanPageResponse searchHistory(LoanHistorySearchRequest request) {
        Page<LoanEntity> page = loans.searchClosed(
                pattern(request.query()), request.outcome(),
                PageRequest.of(request.page(), request.size()));
        return toPageResponse(page);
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
        return loans.findRecipients(pattern(query), SUGGESTIONS);
    }

    private Loan close(LoanEntity entity, LoanOutcome outcome, LocalDate date, String note, String dateField) {
        Loan loan = mapper.toDomain(entity);
        loan.close(outcome, date, note, dateField);
        loans.save(mapper.toEntity(loan, entity.getCopy()));
        return loan;
    }

    private String pattern(String query) {
        return LikePattern.containing(SearchText.normalize(query));
    }

    private LoanPageResponse toPageResponse(Page<LoanEntity> page) {
        List<LoanedCopyResponse> items = page.getContent().stream()
                .map(entity -> new LoanedCopyResponse(
                        copyDtoMapper.toSummary(copyMapper.toDomain(entity.getCopy())),
                        dtoMapper.toResponse(mapper.toDomain(entity))))
                .toList();
        return new LoanPageResponse(
                items, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    private CopyEntity loadCopy(Integer id) {
        return copies.findById(id).orElseThrow(() -> new CopyNotFoundException(id));
    }
}
