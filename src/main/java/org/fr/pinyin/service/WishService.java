package org.fr.pinyin.service;

import java.time.Clock;
import java.util.EnumMap;
import java.util.Map;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.domain.Wish;
import org.fr.pinyin.domain.WishStatus;
import org.fr.pinyin.dto.CopyRequest;
import org.fr.pinyin.dto.CopyResponse;
import org.fr.pinyin.dto.WishCountsResponse;
import org.fr.pinyin.dto.WishPageResponse;
import org.fr.pinyin.dto.WishRequest;
import org.fr.pinyin.dto.WishResponse;
import org.fr.pinyin.dto.WishSearchRequest;
import org.fr.pinyin.entity.WishEntity;
import org.fr.pinyin.exception.WishNotFoundException;
import org.fr.pinyin.exception.WishStateException;
import org.fr.pinyin.mapper.WishDtoMapper;
import org.fr.pinyin.mapper.WishMapper;
import org.fr.pinyin.repository.StatusCount;
import org.fr.pinyin.repository.WishRepository;
import org.fr.pinyin.repository.WishSorting;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Books the owner wants to buy, until they are acquired or given up. */
@Service
public class WishService {

    private final WishRepository wishes;
    private final WishMapper mapper;
    private final WishDtoMapper dtoMapper;
    private final CoverColorPicker coverColorPicker;
    private final Clock clock;
    private final CopyService copies;

    public WishService(WishRepository wishes, WishMapper mapper, WishDtoMapper dtoMapper,
            CoverColorPicker coverColorPicker, Clock clock, CopyService copies) {
        this.wishes = wishes;
        this.mapper = mapper;
        this.dtoMapper = dtoMapper;
        this.coverColorPicker = coverColorPicker;
        this.clock = clock;
        this.copies = copies;
    }

    @Transactional
    public WishResponse create(WishRequest request) {
        Wish wish = new Wish(request.title(), coverColorPicker.pick(), clock.instant());
        dtoMapper.apply(request, wish);
        return respond(wishes.save(mapper.write(wish, new WishEntity())));
    }

    @Transactional(readOnly = true)
    public WishPageResponse search(WishSearchRequest request) {
        Page<WishEntity> page = wishes.search(
                request.status(),
                LikePattern.containing(SearchText.normalize(request.query())),
                PageRequest.of(request.page(), request.size(), WishSorting.of(request.sort())));
        return new WishPageResponse(
                page.getContent().stream().map(this::respond).toList(), request.page(), request.size(),
                page.getTotalElements(), page.getTotalPages());
    }

    @Transactional(readOnly = true)
    public WishCountsResponse counts() {
        Map<WishStatus, Long> totals = new EnumMap<>(WishStatus.class);
        for (StatusCount count : wishes.countByStatus()) {
            totals.put(count.status(), count.total());
        }
        return new WishCountsResponse(
                totals.getOrDefault(WishStatus.PENDING, 0L),
                totals.getOrDefault(WishStatus.FULFILLED, 0L),
                totals.getOrDefault(WishStatus.ABANDONED, 0L));
    }

    @Transactional(readOnly = true)
    public WishResponse findById(Integer id) {
        return respond(load(id));
    }

    @Transactional
    public WishResponse update(Integer id, WishRequest request) {
        WishEntity entity = load(id);
        Wish wish = mapper.toDomain(entity);
        requirePending(wish, "Só um desejo pendente pode ser alterado.");
        dtoMapper.apply(request, wish);
        return respond(mapper.write(wish, entity));
    }

    /** What was acquired stays as the record of the copy that came from it. */
    @Transactional
    public void delete(Integer id) {
        WishEntity entity = load(id);
        if (entity.getStatus() == WishStatus.FULFILLED) {
            throw new WishStateException("Um desejo realizado fica como registro do exemplar adquirido.");
        }
        wishes.delete(entity);
    }

    @Transactional
    public WishResponse abandon(Integer id) {
        WishEntity entity = load(id);
        Wish wish = mapper.toDomain(entity);
        requirePending(wish, "Só um desejo pendente pode ser abandonado.");
        wish.abandon();
        return respond(mapper.write(wish, entity));
    }

    @Transactional
    public WishResponse resume(Integer id) {
        WishEntity entity = load(id);
        Wish wish = mapper.toDomain(entity);
        if (wish.getStatus() != WishStatus.ABANDONED) {
            throw new WishStateException("Só um desejo desistido pode voltar a ser desejado.");
        }
        wish.resume();
        return respond(mapper.write(wish, entity));
    }

    /**
     * Registers the copy and marks the wish in the same transaction. A wish is acquired only once, so sending the
     * same acquisition again does not create another copy.
     */
    @Transactional
    public CopyResponse acquire(Integer id, CopyRequest request) {
        WishEntity entity = load(id);
        Wish wish = mapper.toDomain(entity);
        if (wish.getStatus() == WishStatus.FULFILLED) {
            throw new WishStateException("Este desejo já foi realizado.");
        }
        requirePending(wish, "Volte a desejar antes de registrar a aquisição.");
        CopyResponse copy = copies.register(request);
        wish.fulfillWith(copy.id());
        mapper.write(wish, entity);
        return copy;
    }

    private void requirePending(Wish wish, String message) {
        if (!wish.isPending()) {
            throw new WishStateException(message);
        }
    }

    private WishResponse respond(WishEntity entity) {
        return dtoMapper.toResponse(mapper.toDomain(entity));
    }

    private WishEntity load(Integer id) {
        return wishes.findById(id).orElseThrow(() -> new WishNotFoundException(id));
    }
}
