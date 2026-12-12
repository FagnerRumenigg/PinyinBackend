package org.fr.pinyin.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.domain.Shelf;
import org.fr.pinyin.dto.CopySummaryResponse;
import org.fr.pinyin.dto.ShelfCopiesRequest;
import org.fr.pinyin.dto.ShelfDetailResponse;
import org.fr.pinyin.dto.ShelfRequest;
import org.fr.pinyin.dto.ShelfResponse;
import org.fr.pinyin.dto.ShelfRowResponse;
import org.fr.pinyin.entity.CopyEntity;
import org.fr.pinyin.entity.ShelfCopyEntity;
import org.fr.pinyin.entity.ShelfEntity;
import org.fr.pinyin.entity.ShelfRowEntity;
import org.fr.pinyin.exception.CopyNotFoundException;
import org.fr.pinyin.exception.CopyRemovedException;
import org.fr.pinyin.exception.InvalidFieldException;
import org.fr.pinyin.exception.ShelfNotFoundException;
import org.fr.pinyin.exception.ShelfRowNotFoundException;
import org.fr.pinyin.mapper.CopyDtoMapper;
import org.fr.pinyin.mapper.CopyMapper;
import org.fr.pinyin.mapper.ShelfMapper;
import org.fr.pinyin.repository.CopyRemovalRepository;
import org.fr.pinyin.repository.CopyRepository;
import org.fr.pinyin.repository.ShelfCopyRepository;
import org.fr.pinyin.repository.ShelfRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Creating shelves, their levels, and choosing where the copies are. */
@Service
public class ShelfService {

    private final ShelfRepository shelves;
    private final ShelfCopyRepository placements;
    private final CopyRepository copies;
    private final CopyRemovalRepository removals;
    private final ShelfMapper mapper;
    private final CopyMapper copyMapper;
    private final CopyDtoMapper copyDtoMapper;

    public ShelfService(ShelfRepository shelves, ShelfCopyRepository placements, CopyRepository copies,
            CopyRemovalRepository removals, ShelfMapper mapper, CopyMapper copyMapper,
            CopyDtoMapper copyDtoMapper) {
        this.shelves = shelves;
        this.placements = placements;
        this.copies = copies;
        this.removals = removals;
        this.mapper = mapper;
        this.copyMapper = copyMapper;
        this.copyDtoMapper = copyDtoMapper;
    }

    /** A new shelf has one level. */
    @Transactional
    public ShelfDetailResponse create(ShelfRequest request) {
        Shelf shelf = new Shelf(request.name());
        if (shelves.existsBySearchName(SearchText.normalize(shelf.getName()))) {
            throw nameTaken();
        }
        ShelfEntity entity = mapper.write(shelf, new ShelfEntity());
        entity.addRow();
        return describe(shelves.save(entity));
    }

    @Transactional(readOnly = true)
    public List<ShelfResponse> list() {
        return shelves.findAllByOrderBySearchName().stream()
                .map(shelf -> new ShelfResponse(
                        shelf.getId(), shelf.getName(), shelf.getRows().size(),
                        placements.countInLibraryOf(shelf.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ShelfDetailResponse findById(Integer id) {
        return describe(load(id));
    }

    @Transactional
    public ShelfDetailResponse update(Integer id, ShelfRequest request) {
        ShelfEntity entity = load(id);
        Shelf shelf = mapper.toDomain(entity);
        shelf.rename(request.name());
        if (shelves.existsBySearchNameAndIdNot(SearchText.normalize(shelf.getName()), id)) {
            throw nameTaken();
        }
        return describe(mapper.write(shelf, entity));
    }

    /** The copies stay in the library, without a shelf. */
    @Transactional
    public void delete(Integer id) {
        load(id);
        placements.deleteOnShelf(id);
        shelves.delete(load(id));
    }

    @Transactional
    public ShelfDetailResponse addRow(Integer id) {
        ShelfEntity shelf = load(id);
        shelf.addRow();
        shelves.flush();
        return describe(shelf);
    }

    /** Its copies stay in the library, without a shelf. A shelf keeps at least one level. */
    @Transactional
    public ShelfDetailResponse removeRow(Integer id, Integer rowId) {
        ShelfEntity shelf = load(id);
        if (shelf.getRows().size() == 1) {
            throw new InvalidFieldException("rows", "A estante precisa ter ao menos uma prateleira.");
        }
        rowOf(shelf, rowId);
        placements.deleteOnRow(rowId);
        // The bulk delete leaves the loaded objects behind
        ShelfEntity current = load(id);
        current.removeRow(rowOf(current, rowId));
        // The level is deleted before the others are renumbered, or two would share a number
        shelves.flush();
        current.renumberRows();
        return describe(current);
    }

    /** The copies go to the end of the level, whether they were on another shelf or on none. */
    @Transactional
    public ShelfDetailResponse place(Integer id, Integer rowId, ShelfCopiesRequest request) {
        ShelfEntity shelf = load(id);
        ShelfRowEntity row = rowOf(shelf, rowId);
        int position = placements.nextPositionIn(rowId);
        for (Integer copyId : request.copyIds()) {
            CopyEntity copy = copies.findById(copyId).orElseThrow(() -> new CopyNotFoundException(copyId));
            if (removals.existsByCopyIdAndRestoredAtIsNull(copyId)) {
                throw new CopyRemovedException(copyId);
            }
            ShelfCopyEntity placement = placements.findById(copyId).orElse(null);
            if (placement == null) {
                placements.save(new ShelfCopyEntity(copy, row, position));
            } else {
                placement.moveTo(row, position);
            }
            position++;
        }
        placements.flush();
        return describe(shelf);
    }

    /** Copies that are not on this shelf are left as they are. */
    @Transactional
    public ShelfDetailResponse takeOut(Integer id, ShelfCopiesRequest request) {
        ShelfEntity shelf = load(id);
        for (Integer copyId : request.copyIds()) {
            placements.findById(copyId)
                    .filter(placement -> placement.getRow().getShelf().getId().equals(id))
                    .ifPresent(placements::delete);
        }
        placements.flush();
        return describe(shelf);
    }

    private ShelfDetailResponse describe(ShelfEntity shelf) {
        Map<Integer, List<CopySummaryResponse>> byRow = new LinkedHashMap<>();
        for (ShelfCopyEntity placement : placements.findInLibraryOf(shelf.getId())) {
            byRow.computeIfAbsent(placement.getRow().getId(), key -> new java.util.ArrayList<>())
                    .add(copyDtoMapper.toSummary(copyMapper.toDomain(placement.getCopy())));
        }
        List<ShelfRowResponse> rows = shelf.getRows().stream()
                .map(row -> new ShelfRowResponse(row.getId(), row.getPosition(), byRow.getOrDefault(row.getId(), List.of())))
                .toList();
        return new ShelfDetailResponse(shelf.getId(), shelf.getName(), rows);
    }

    private ShelfEntity load(Integer id) {
        return shelves.findById(id).orElseThrow(() -> new ShelfNotFoundException(id));
    }

    private ShelfRowEntity rowOf(ShelfEntity shelf, Integer rowId) {
        return shelf.getRows().stream()
                .filter(row -> row.getId().equals(rowId))
                .findFirst()
                .orElseThrow(() -> new ShelfRowNotFoundException(rowId));
    }

    private InvalidFieldException nameTaken() {
        return new InvalidFieldException("name", "Já existe uma estante com esse nome.");
    }
}
