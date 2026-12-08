package org.fr.pinyin.service;

import java.time.Clock;
import org.fr.pinyin.domain.Removal;
import org.fr.pinyin.dto.RemovalRequest;
import org.fr.pinyin.dto.RemovalResponse;
import org.fr.pinyin.entity.CopyEntity;
import org.fr.pinyin.exception.CopyNotFoundException;
import org.fr.pinyin.exception.CopyNotRemovedException;
import org.fr.pinyin.exception.CopyRemovedException;
import org.fr.pinyin.mapper.RemovalDtoMapper;
import org.fr.pinyin.mapper.RemovalMapper;
import org.fr.pinyin.repository.CopyRemovalRepository;
import org.fr.pinyin.repository.CopyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Departures from the collection and their reversal. */
@Service
public class RemovalService {

    private final CopyRepository copies;
    private final CopyRemovalRepository removals;
    private final RemovalMapper mapper;
    private final RemovalDtoMapper dtoMapper;
    private final Clock clock;

    public RemovalService(CopyRepository copies, CopyRemovalRepository removals,
            RemovalMapper mapper, RemovalDtoMapper dtoMapper, Clock clock) {
        this.copies = copies;
        this.removals = removals;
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

    private CopyEntity loadCopy(Integer id) {
        return copies.findById(id).orElseThrow(() -> new CopyNotFoundException(id));
    }
}
