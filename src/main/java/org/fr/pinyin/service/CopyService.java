package org.fr.pinyin.service;

import java.time.Clock;
import org.fr.pinyin.domain.Copy;
import org.fr.pinyin.dto.CopyResponse;
import org.fr.pinyin.dto.CreateCopyRequest;
import org.fr.pinyin.entity.CopyEntity;
import org.fr.pinyin.mapper.CopyDtoMapper;
import org.fr.pinyin.mapper.CopyMapper;
import org.fr.pinyin.repository.CopyRepository;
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
    public CopyResponse register(CreateCopyRequest request) {
        Copy copy = dtoMapper.toDomain(request, coverColorPicker.pick(), clock.instant());
        CopyEntity saved = repository.save(mapper.toEntity(copy));
        return dtoMapper.toResponse(mapper.toDomain(saved));
    }
}
