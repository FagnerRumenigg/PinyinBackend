package org.fr.pinyin.service;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.fr.pinyin.exception.InvalidFieldException;
import org.fr.pinyin.domain.CopyOrder;
import org.fr.pinyin.domain.Copy;
import org.fr.pinyin.dto.CollectionNameResponse;
import org.fr.pinyin.dto.CopyPageResponse;
import org.fr.pinyin.dto.CopyResponse;
import org.fr.pinyin.dto.CopySearchRequest;
import org.fr.pinyin.dto.ListedCopyResponse;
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
    private final CopyMembership membership;
    private final CopyTextSearch textSearch;

    public CopyService(CopyRepository repository, CopyMapper mapper, CopyDtoMapper dtoMapper,
            CoverColorPicker coverColorPicker, Clock clock, CopyRemovalRepository removals,
            RemovalMapper removalMapper, RemovalDtoMapper removalDtoMapper, LoanRepository loans,
            LoanMapper loanMapper, LoanDtoMapper loanDtoMapper, CopyMembership membership,
            CopyTextSearch textSearch) {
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
        this.membership = membership;
        this.textSearch = textSearch;
    }

    @Transactional
    public CopyResponse register(CopyRequest request) {
        return register(request, coverColorPicker.pick());
    }

    /** For copies that must look alike, as the volumes of a series. */
    @Transactional
    public CopyResponse register(CopyRequest request, String fallbackCoverColor) {
        Copy copy = dtoMapper.toDomain(request, fallbackCoverColor, clock.instant());
        CopyEntity saved = repository.save(mapper.toEntity(copy));
        membership.choose(saved, request.collectionIds());
        return dtoMapper.toResponse(mapper.toDomain(saved), null, null, membership.of(saved.getId()));
    }

    @Transactional(readOnly = true)
    public CopyResponse findById(Integer id) {
        Copy copy = load(id);
        RemovalResponse removal = removals.findByCopyIdAndRestoredAtIsNull(id)
                .map(removalMapper::toDomain)
                .map(removalDtoMapper::toResponse)
                .orElse(null);
        return dtoMapper.toResponse(copy, removal, openLoan(id), membership.of(id));
    }

    @Transactional
    public CopyResponse update(Integer id, CopyRequest request) {
        Copy copy = load(id);
        if (removals.existsByCopyIdAndRestoredAtIsNull(id)) {
            throw new CopyRemovedException(id);
        }
        dtoMapper.apply(request, copy);
        CopyEntity saved = repository.save(mapper.toEntity(copy));
        membership.choose(saved, request.collectionIds());
        return dtoMapper.toResponse(mapper.toDomain(saved), null, openLoan(id), membership.of(id));
    }

    @Transactional(readOnly = true)
    public CopyPageResponse search(CopySearchRequest request) {
        TextMatch text = textSearch.match(request.query(), request.searchAuthors());
        Page<CopyEntity> page = find(request, text);

        return new CopyPageResponse(
                list(page.getContent()), request.page(), request.size(), page.getTotalElements(),
                page.getTotalPages());
    }

    private Page<CopyEntity> find(CopySearchRequest request, TextMatch text) {
        PageRequest page = PageRequest.of(request.page(), request.size(), CopySorting.of(request.sort()));
        if (request.sort() != CopyOrder.MANUAL) {
            return repository.search(
                    text.titlePattern(), text.isbn(), text.authorWorkIds(), request.collectionId(),
                    request.excludedCollectionId(), request.lent(), request.unplaced(), page);
        }
        if (request.collectionId() == null) {
            throw new InvalidFieldException("sort", "A ordem manual só existe dentro de uma coleção.");
        }
        return repository.searchInManualOrder(
                text.titlePattern(), text.isbn(), text.authorWorkIds(), request.collectionId(),
                request.excludedCollectionId(), request.lent(), request.unplaced(), page);
    }

    private List<ListedCopyResponse> list(List<CopyEntity> copies) {
        List<Integer> ids = copies.stream().map(CopyEntity::getId).toList();
        Set<Integer> lent = loans.findLentAmong(ids);
        Map<Integer, List<CollectionNameResponse>> collections = membership.of(ids);
        return copies.stream()
                .map(mapper::toDomain)
                .map(copy -> dtoMapper.toListed(
                        copy, lent.contains(copy.getId()), collections.getOrDefault(copy.getId(), List.of())))
                .toList();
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
