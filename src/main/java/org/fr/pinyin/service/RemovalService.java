package org.fr.pinyin.service;

import java.time.Clock;
import java.util.List;
import org.fr.pinyin.domain.Removal;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.dto.RemovalRequest;
import org.fr.pinyin.dto.RemovalResponse;
import org.fr.pinyin.dto.RemovalSearchRequest;
import org.fr.pinyin.dto.RemovedCopyPageResponse;
import org.fr.pinyin.dto.RemovedCopyResponse;
import org.fr.pinyin.entity.CopyEntity;
import org.fr.pinyin.entity.CopyRemovalEntity;
import org.fr.pinyin.exception.CopyNotFoundException;
import org.fr.pinyin.exception.CopyNotRemovedException;
import org.fr.pinyin.exception.CopyRemovedException;
import org.fr.pinyin.mapper.CopyDtoMapper;
import org.fr.pinyin.mapper.CopyMapper;
import org.fr.pinyin.mapper.RemovalDtoMapper;
import org.fr.pinyin.mapper.RemovalMapper;
import org.fr.pinyin.repository.CopyRemovalRepository;
import org.fr.pinyin.repository.CopyRepository;
import org.fr.pinyin.repository.RemovalSorting;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Departures from the collection and their reversal. */
@Service
public class RemovalService {

    private final CopyRepository copies;
    private final CopyRemovalRepository removals;
    private final LoanService loans;
    private final CopyMapper copyMapper;
    private final CopyDtoMapper copyDtoMapper;
    private final RemovalMapper mapper;
    private final RemovalDtoMapper dtoMapper;
    private final Clock clock;

    public RemovalService(CopyRepository copies, CopyRemovalRepository removals, CopyMapper copyMapper,
            CopyDtoMapper copyDtoMapper, RemovalMapper mapper, RemovalDtoMapper dtoMapper, Clock clock,
            LoanService loans) {
        this.copies = copies;
        this.removals = removals;
        this.loans = loans;
        this.copyMapper = copyMapper;
        this.copyDtoMapper = copyDtoMapper;
        this.mapper = mapper;
        this.dtoMapper = dtoMapper;
        this.clock = clock;
    }

    @Transactional
    public RemovalResponse remove(Integer copyId, RemovalRequest request) {
        CopyEntity copy = loadCopy(copyId);
        if (removals.existsByCopyIdAndRestoredAtIsNull(copyId)) {
            throw new CopyRemovedException(copyId);
        }
        // Same transaction: the loan is closed only if the copy really leaves
        loans.closeForRemoval(copyId, request.loanOutcome(), request.removedOn());
        Removal removal = dtoMapper.toDomain(request);
        removals.save(mapper.toEntity(removal, copy));
        return dtoMapper.toResponse(removal);
    }

    @Transactional
    public void restore(Integer copyId) {
        CopyEntity copy = loadCopy(copyId);
        Removal removal = removals.findByCopyIdAndRestoredAtIsNull(copyId)
                .map(mapper::toDomain)
                .orElseThrow(() -> new CopyNotRemovedException(copyId));
        removal.restore(clock.instant());
        removals.save(mapper.toEntity(removal, copy));
    }

    @Transactional(readOnly = true)
    public RemovedCopyPageResponse search(RemovalSearchRequest request) {
        Page<CopyRemovalEntity> page = removals.searchOpen(
                LikePattern.containing(SearchText.normalize(request.query())),
                request.reason(),
                PageRequest.of(request.page(), request.size(), RemovalSorting.of(request.sort())));

        List<RemovedCopyResponse> items = page.getContent().stream()
                .map(this::toRemovedCopy)
                .toList();
        return new RemovedCopyPageResponse(
                items, request.page(), request.size(), page.getTotalElements(), page.getTotalPages());
    }

    private RemovedCopyResponse toRemovedCopy(CopyRemovalEntity entity) {
        return new RemovedCopyResponse(
                copyDtoMapper.toSummary(copyMapper.toDomain(entity.getCopy())),
                dtoMapper.toResponse(mapper.toDomain(entity)));
    }

    private CopyEntity loadCopy(Integer id) {
        return copies.findById(id).orElseThrow(() -> new CopyNotFoundException(id));
    }
}
