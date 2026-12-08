package org.fr.pinyin.service;

import java.time.Clock;
import java.util.List;
import org.fr.pinyin.domain.Copy;
import org.fr.pinyin.domain.Isbn;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.dto.CopyPageResponse;
import org.fr.pinyin.dto.CopyResponse;
import org.fr.pinyin.dto.CopySearchRequest;
import org.fr.pinyin.dto.CopySummaryResponse;
import org.fr.pinyin.dto.CopyRequest;
import org.fr.pinyin.dto.LoanResponse;
import org.fr.pinyin.dto.RemovalResponse;
import org.fr.pinyin.entity.CopyEntity;
import org.fr.pinyin.exception.CopyNotFoundException;
import org.fr.pinyin.exception.CopyRemovedException;
import org.fr.pinyin.mapper.CopyDtoMapper;
import org.fr.pinyin.mapper.CopyMapper;
import org.fr.pinyin.mapper.LoanDtoMapper;
import org.fr.pinyin.mapper.LoanMapper;
import org.fr.pinyin.mapper.RemovalDtoMapper;
import org.fr.pinyin.mapper.RemovalMapper;
import org.fr.pinyin.repository.CopyRemovalRepository;
import org.fr.pinyin.repository.CopyRepository;
import org.fr.pinyin.repository.CopySorting;
import org.fr.pinyin.repository.LoanRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CopyService {

    private final CopyRepository repository;
    private final CopyMapper mapper;
    private final CopyDtoMapper dtoMapper;
    private final CoverColorPicker coverColorPicker;
    private final Clock clock;
    private final CopyRemovalRepository removals;
    private final RemovalMapper removalMapper;
    private final RemovalDtoMapper removalDtoMapper;
    private final LoanRepository loans;
    private final LoanMapper loanMapper;
    private final LoanDtoMapper loanDtoMapper;

    public CopyService(CopyRepository repository, CopyMapper mapper, CopyDtoMapper dtoMapper,
            CoverColorPicker coverColorPicker, Clock clock, CopyRemovalRepository removals,
            RemovalMapper removalMapper, RemovalDtoMapper removalDtoMapper, LoanRepository loans,
            LoanMapper loanMapper, LoanDtoMapper loanDtoMapper) {
        this.repository = repository;
        this.mapper = mapper;
        this.dtoMapper = dtoMapper;
        this.coverColorPicker = coverColorPicker;
        this.clock = clock;
        this.removals = removals;
        this.removalMapper = removalMapper;
        this.removalDtoMapper = removalDtoMapper;
        this.loans = loans;
        this.loanMapper = loanMapper;
        this.loanDtoMapper = loanDtoMapper;
    }

    @Transactional
    public CopyResponse register(CopyRequest request) {
        Copy copy = dtoMapper.toDomain(request, coverColorPicker.pick(), clock.instant());
        CopyEntity saved = repository.save(mapper.toEntity(copy));
        return dtoMapper.toResponse(mapper.toDomain(saved));
    }

    @Transactional(readOnly = true)
    public CopyResponse findById(Integer id) {
        Copy copy = load(id);
        RemovalResponse removal = removals.findByCopyIdAndRestoredAtIsNull(id)
                .map(removalMapper::toDomain)
                .map(removalDtoMapper::toResponse)
                .orElse(null);
        return dtoMapper.toResponse(copy, removal, openLoan(id));
    }

    @Transactional
    public CopyResponse update(Integer id, CopyRequest request) {
        Copy copy = load(id);
        if (removals.existsByCopyIdAndRestoredAtIsNull(id)) {
            throw new CopyRemovedException(id);
        }
        dtoMapper.apply(request, copy);
        CopyEntity saved = repository.save(mapper.toEntity(copy));
        return dtoMapper.toResponse(mapper.toDomain(saved), null, openLoan(id));
    }

    @Transactional(readOnly = true)
    public CopyPageResponse search(CopySearchRequest request) {
        String query = request.query();
        String isbn = Isbn.isValid(query) ? new Isbn(query).value() : null;
        Page<CopyEntity> page = repository.search(
                LikePattern.containing(SearchText.normalize(query)), isbn, PageRequest.of(request.page(), request.size(), CopySorting.of(request.sort())));

        List<CopySummaryResponse> items = page.getContent().stream()
                .map(mapper::toDomain)
                .map(dtoMapper::toSummary)
                .toList();
        return new CopyPageResponse(
                items, request.page(), request.size(), page.getTotalElements(), page.getTotalPages());
    }

    private LoanResponse openLoan(Integer copyId) {
        return loans.findByCopyIdAndClosedOnIsNull(copyId)
                .map(loanMapper::toDomain)
                .map(loanDtoMapper::toResponse)
                .orElse(null);
    }

    private Copy load(Integer id) {
        return repository.findById(id)
                .map(mapper::toDomain)
                .orElseThrow(() -> new CopyNotFoundException(id));
    }
}
