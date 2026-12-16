package org.fr.pinyin.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.domain.Shelf;
import org.fr.pinyin.dto.ShelfCopiesRequest;
import org.fr.pinyin.dto.ShelfCopyResponse;
import org.fr.pinyin.dto.ShelfDetailResponse;
import org.fr.pinyin.dto.ShelfLayoutRequest;
import org.fr.pinyin.dto.ShelfListRequest;
import org.fr.pinyin.dto.ShelfPageResponse;
import org.fr.pinyin.dto.ShelfRowLayoutRequest;
import org.fr.pinyin.dto.ShelfRowRequest;
import org.fr.pinyin.dto.ShelfRequest;
import org.fr.pinyin.dto.ShelfResponse;
import org.fr.pinyin.dto.ShelfRowResponse;
import org.fr.pinyin.domain.SeriesKey;
import org.fr.pinyin.entity.EditionEntity;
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
import org.fr.pinyin.repository.LoanRepository;
import org.fr.pinyin.repository.ShelfCopyRepository;
import org.fr.pinyin.repository.ShelfRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Creating shelves, their levels, and choosing where the copies are. */
@Service
public class ShelfService {

    private final ShelfRepository shelves;
    private final ShelfCopyRepository placements;
    private final CopyRepository copies;
    private final CopyRemovalRepository removals;
    private final LoanRepository loans;
    private final ShelfMapper mapper;
    private final CopyMapper copyMapper;
    private final CopyDtoMapper copyDtoMapper;

    public ShelfService(ShelfRepository shelves, ShelfCopyRepository placements, CopyRepository copies,
            CopyRemovalRepository removals, ShelfMapper mapper, CopyMapper copyMapper,
            CopyDtoMapper copyDtoMapper, LoanRepository loans) {
        this.shelves = shelves;
        this.placements = placements;
        this.copies = copies;
        this.removals = removals;
        this.mapper = mapper;
        this.copyMapper = copyMapper;
        this.copyDtoMapper = copyDtoMapper;
        this.loans = loans;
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
    public ShelfPageResponse list(ShelfListRequest request) {
        Page<ShelfEntity> page = shelves.findAll(
                PageRequest.of(request.page(), request.size(), Sort.by("searchName")));
        List<ShelfResponse> items = page.getContent().stream()
                .map(shelf -> new ShelfResponse(
                        shelf.getId(), shelf.getName(), shelf.getRows().size(),
                        placements.countInLibraryOf(shelf.getId())))
                .toList();
        return new ShelfPageResponse(
                items, request.page(), request.size(), page.getTotalElements(), page.getTotalPages());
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

    @Transactional
    public ShelfDetailResponse renameRow(Integer id, Integer rowId, ShelfRowRequest request) {
        ShelfEntity shelf = load(id);
        rowOf(shelf, rowId).rename(request.name());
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
                // It joins the last pile of where it arrives
                leavePile(placement);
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
                    .ifPresent(this::takeOff);
        }
        placements.flush();
        return describe(shelf);
    }

    /** Takes the copies off whatever shelf they are on, as when they are deleted. */
    @Transactional
    public void takeOffShelves(Collection<Integer> copyIds) {
        copyIds.forEach(copyId -> placements.findById(copyId).ifPresent(this::takeOff));
        placements.flush();
    }

    private void takeOff(ShelfCopyEntity placement) {
        leavePile(placement);
        placements.delete(placement);
    }

    /**
     * Puts every copy of the shelf where the user left it. All the copies that are in the library
     * and on this shelf must come, each once, so that nothing is lost by an outdated screen.
     */
    @Transactional
    public ShelfDetailResponse arrange(Integer id, ShelfLayoutRequest request) {
        ShelfEntity shelf = load(id);
        Map<Integer, ShelfCopyEntity> onShelf = new LinkedHashMap<>();
        placements.findInLibraryOf(id).forEach(placement -> onShelf.put(placement.getCopy().getId(), placement));

        Set<Integer> seen = new HashSet<>();
        for (ShelfRowLayoutRequest layout : request.rows()) {
            ShelfRowEntity row = rowOf(shelf, layout.rowId());
            int position = 1;
            for (Integer copyId : layout.copyIds()) {
                ShelfCopyEntity placement = onShelf.get(copyId);
                if (placement == null || !seen.add(copyId)) {
                    throw outdatedLayout();
                }
                placement.moveTo(row, position++);
                if (layout.pileStarts() != null) {
                    placement.setStartsPile(layout.pileStarts().contains(copyId));
                }
            }
        }
        if (seen.size() != onShelf.size()) {
            throw outdatedLayout();
        }
        placements.flush();
        return describe(shelf);
    }

    /**
     * Sorts the copies of the shelf by series, volume and then title, keeping how many are on each
     * level. Copies without a series come after the ones with it. Each series gets its own pile.
     */
    @Transactional
    public ShelfDetailResponse organize(Integer id) {
        ShelfEntity shelf = load(id);
        List<ShelfCopyEntity> current = placements.findInLibraryOf(id);
        List<ShelfCopyEntity> sorted = new ArrayList<>(current);
        sorted.sort(BY_SERIES_VOLUME_AND_TITLE);

        Map<Integer, Integer> sizes = new LinkedHashMap<>();
        shelf.getRows().forEach(row -> sizes.put(row.getId(), 0));
        current.forEach(placement -> sizes.merge(placement.getRow().getId(), 1, Integer::sum));

        int next = 0;
        for (ShelfRowEntity row : shelf.getRows()) {
            SeriesKey series = null;
            for (int position = 1; position <= sizes.get(row.getId()); position++) {
                ShelfCopyEntity placement = sorted.get(next++);
                SeriesKey previous = series;
                series = seriesOf(placement);
                placement.moveTo(row, position);
                placement.setStartsPile(position > 1 && !Objects.equals(previous, series));
            }
        }
        placements.flush();
        return describe(shelf);
    }

    /** Null outside a series, whatever the edition. */
    private SeriesKey seriesOf(ShelfCopyEntity placement) {
        EditionEntity edition = placement.getCopy().getEdition();
        return edition.getSearchSeries() == null
                ? null
                : new SeriesKey(edition.getSearchSeries(), edition.getSearchEditionName());
    }

    private static final Comparator<ShelfCopyEntity> BY_SERIES_VOLUME_AND_TITLE = Comparator
            .comparing((ShelfCopyEntity placement) -> placement.getCopy().getEdition().getSearchSeries(),
                    Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(placement -> placement.getCopy().getEdition().getSearchEditionName(),
                    Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparing(placement -> placement.getCopy().getEdition().getVolume(),
                    Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparing(placement -> placement.getCopy().getEdition().getWork().getSearchTitle(),
                    Comparator.nullsLast(Comparator.naturalOrder()));

    private InvalidFieldException outdatedLayout() {
        return new InvalidFieldException("rows",
                "A estante mudou. Atualize a tela e organize de novo.");
    }

    /** A copy that leaves the beginning of a pile hands the pile to the one that was after it. */
    private void leavePile(ShelfCopyEntity placement) {
        if (placement.isStartsPile()) {
            placements.findFirstByRowIdAndPositionGreaterThanOrderByPosition(
                            placement.getRow().getId(), placement.getPosition())
                    .ifPresent(next -> next.setStartsPile(true));
            placement.setStartsPile(false);
        }
    }

    private ShelfDetailResponse describe(ShelfEntity shelf) {
        List<ShelfCopyEntity> shelved = placements.findInLibraryOf(shelf.getId());
        Set<Integer> lent = loans.findLentAmong(
                shelved.stream().map(placement -> placement.getCopy().getId()).toList());
        Map<Integer, List<ShelfCopyResponse>> byRow = new LinkedHashMap<>();
        for (ShelfCopyEntity placement : shelved) {
            byRow.computeIfAbsent(placement.getRow().getId(), key -> new ArrayList<>())
                    .add(copyDtoMapper.toShelved(
                            copyMapper.toDomain(placement.getCopy()),
                            lent.contains(placement.getCopy().getId()),
                            placement.isStartsPile()));
        }
        List<ShelfRowResponse> rows = shelf.getRows().stream()
                .map(row -> new ShelfRowResponse(
                        row.getId(), row.getPosition(), row.getName(), byRow.getOrDefault(row.getId(), List.of())))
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
