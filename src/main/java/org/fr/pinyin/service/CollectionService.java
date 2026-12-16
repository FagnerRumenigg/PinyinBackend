package org.fr.pinyin.service;

import java.util.ArrayList;
import java.util.List;
import org.fr.pinyin.domain.CopyCollection;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.dto.CollectionCopiesRequest;
import org.fr.pinyin.dto.CollectionPageResponse;
import org.fr.pinyin.dto.CollectionRequest;
import org.fr.pinyin.dto.CollectionResponse;
import org.fr.pinyin.dto.CollectionSearchRequest;
import org.fr.pinyin.dto.CopySummaryResponse;
import org.fr.pinyin.entity.CollectionPlacementEntity;
import org.fr.pinyin.entity.CopyCollectionEntity;
import org.fr.pinyin.entity.CopyEntity;
import org.fr.pinyin.exception.CollectionNotFoundException;
import org.fr.pinyin.exception.CopyNotFoundException;
import org.fr.pinyin.exception.CopyRemovedException;
import org.fr.pinyin.exception.InvalidFieldException;
import org.fr.pinyin.mapper.CollectionDtoMapper;
import org.fr.pinyin.mapper.CollectionMapper;
import org.fr.pinyin.mapper.CopyDtoMapper;
import org.fr.pinyin.mapper.CopyMapper;
import org.fr.pinyin.repository.CollectionPlacementRepository;
import org.fr.pinyin.repository.CollectionRepository;
import org.fr.pinyin.repository.CollectionSorting;
import org.fr.pinyin.repository.CopyRemovalRepository;
import org.fr.pinyin.repository.CopyRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Creating collections and choosing what is in them. */
@Service
public class CollectionService {

    private static final int PREVIEW_SIZE = 3;

    private final CollectionRepository collections;
    private final CopyRepository copies;
    private final CopyRemovalRepository removals;
    private final CollectionMapper mapper;
    private final CollectionDtoMapper dtoMapper;
    private final CopyMapper copyMapper;
    private final CopyDtoMapper copyDtoMapper;
    private final CollectionPlacementRepository placements;

    public CollectionService(CollectionRepository collections, CopyRepository copies, CopyRemovalRepository removals,
            CollectionMapper mapper, CollectionDtoMapper dtoMapper, CopyMapper copyMapper,
            CopyDtoMapper copyDtoMapper, CollectionPlacementRepository placements) {
        this.collections = collections;
        this.copies = copies;
        this.removals = removals;
        this.mapper = mapper;
        this.dtoMapper = dtoMapper;
        this.copyMapper = copyMapper;
        this.copyDtoMapper = copyDtoMapper;
        this.placements = placements;
    }

    @Transactional
    public CollectionResponse create(CollectionRequest request) {
        CopyCollection collection = dtoMapper.toDomain(request);
        if (collections.existsBySearchName(SearchText.normalize(collection.getName()))) {
            throw nameTaken();
        }
        return describe(collections.save(mapper.write(collection, new CopyCollectionEntity())));
    }

    @Transactional(readOnly = true)
    public CollectionPageResponse search(CollectionSearchRequest request) {
        String pattern = LikePattern.containing(SearchText.normalize(request.query()));
        Page<CopyCollectionEntity> page = collections.search(
                pattern,
                !request.ids().isEmpty(),
                request.ids(),
                PageRequest.of(request.page(), request.size(), CollectionSorting.of(request.sort())));
        return new CollectionPageResponse(
                page.getContent().stream().map(this::describe).toList(),
                request.page(), request.size(), page.getTotalElements(), page.getTotalPages());
    }

    @Transactional(readOnly = true)
    public CollectionResponse findById(Integer id) {
        return describe(load(id));
    }

    @Transactional
    public CollectionResponse update(Integer id, CollectionRequest request) {
        CopyCollectionEntity entity = load(id);
        CopyCollection collection = mapper.toDomain(entity);
        dtoMapper.apply(request, collection);
        if (collections.existsBySearchNameAndIdNot(SearchText.normalize(collection.getName()), id)) {
            throw nameTaken();
        }
        return describe(mapper.write(collection, entity));
    }

    /** The copies stay in the library. */
    @Transactional
    public void delete(Integer id) {
        collections.delete(load(id));
    }

    /** A copy that is already there is not repeated. */
    @Transactional
    public CollectionResponse add(Integer id, CollectionCopiesRequest request) {
        CopyCollectionEntity collection = load(id);
        for (Integer copyId : request.copyIds()) {
            CopyEntity copy = loadCopy(copyId);
            if (removals.existsByCopyIdAndRestoredAtIsNull(copyId)) {
                throw new CopyRemovedException(copyId);
            }
            collection.add(copy);
        }
        return describe(collection);
    }

    @Transactional
    public CollectionResponse takeOut(Integer id, CollectionCopiesRequest request) {
        CopyCollectionEntity collection = load(id);
        request.copyIds().forEach(copyId -> collection.remove(loadCopy(copyId)));
        return describe(collection);
    }

    /** Puts the copy in that place of the order of the user and numbers all of them again. */
    @Transactional
    public void move(Integer id, Integer copyId, int position) {
        load(id);
        List<CollectionPlacementEntity> order = new ArrayList<>(placements.findInOrder(id));
        CollectionPlacementEntity moved = order.stream()
                .filter(placement -> placement.getCopyId().equals(copyId))
                .findFirst()
                .orElseThrow(() -> new InvalidFieldException("copyId", "O exemplar não está nesta coleção."));
        order.remove(moved);
        order.add(Math.min(position, order.size()), moved);
        for (int index = 0; index < order.size(); index++) {
            order.get(index).setPosition(index);
        }
    }

    private CollectionResponse describe(CopyCollectionEntity entity) {
        List<CopyEntity> inLibrary = collections.findCopiesInLibrary(entity.getId());
        List<CopySummaryResponse> preview = inLibrary.stream()
                .limit(PREVIEW_SIZE)
                .map(copyMapper::toDomain)
                .map(copyDtoMapper::toSummary)
                .toList();
        return dtoMapper.toResponse(mapper.toDomain(entity), inLibrary.size(), preview);
    }

    private CopyCollectionEntity load(Integer id) {
        return collections.findById(id).orElseThrow(() -> new CollectionNotFoundException(id));
    }

    private CopyEntity loadCopy(Integer id) {
        return copies.findById(id).orElseThrow(() -> new CopyNotFoundException(id));
    }

    private InvalidFieldException nameTaken() {
        return new InvalidFieldException("name", "Já existe uma coleção com esse nome.");
    }
}
