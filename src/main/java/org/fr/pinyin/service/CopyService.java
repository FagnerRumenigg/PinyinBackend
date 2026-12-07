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
import org.fr.pinyin.entity.CopyEntity;
import org.fr.pinyin.exception.CopyNotFoundException;
import org.fr.pinyin.mapper.CopyDtoMapper;
import org.fr.pinyin.mapper.CopyMapper;
import org.fr.pinyin.repository.CopyRepository;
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

    public CopyService(CopyRepository repository, CopyMapper mapper, CopyDtoMapper dtoMapper,
            CoverColorPicker coverColorPicker, Clock clock) {
        this.repository = repository;
        this.mapper = mapper;
        this.dtoMapper = dtoMapper;
        this.coverColorPicker = coverColorPicker;
        this.clock = clock;
    }

    @Transactional
    public CopyResponse register(CopyRequest request) {
        Copy copy = dtoMapper.toDomain(request, coverColorPicker.pick(), clock.instant());
        CopyEntity saved = repository.save(mapper.toEntity(copy));
        return dtoMapper.toResponse(mapper.toDomain(saved));
    }

    @Transactional(readOnly = true)
    public CopyResponse findById(Integer id) {
        return dtoMapper.toResponse(load(id));
    }

    @Transactional
    public CopyResponse update(Integer id, CopyRequest request) {
        Copy copy = load(id);
        dtoMapper.apply(request, copy);
        CopyEntity saved = repository.save(mapper.toEntity(copy));
        return dtoMapper.toResponse(mapper.toDomain(saved));
    }

    @Transactional(readOnly = true)
    public CopyPageResponse search(CopySearchRequest request) {
        String query = request.query();
        String isbn = Isbn.isValid(query) ? new Isbn(query).value() : null;
        Page<CopyEntity> page = repository.search(
                containing(SearchText.normalize(query)), isbn, PageRequest.of(request.page(), request.size()));

        List<CopySummaryResponse> items = page.getContent().stream()
                .map(mapper::toDomain)
                .map(dtoMapper::toSummary)
                .toList();
        return new CopyPageResponse(
                items, request.page(), request.size(), page.getTotalElements(), page.getTotalPages());
    }

    private Copy load(Integer id) {
        return repository.findById(id)
                .map(mapper::toDomain)
                .orElseThrow(() -> new CopyNotFoundException(id));
    }

    /** LIKE pattern in which the characters typed by the user have no special meaning. */
    private String containing(String text) {
        String literal = text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + literal + "%";
    }
}
