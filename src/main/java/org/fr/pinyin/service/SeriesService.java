package org.fr.pinyin.service;

import java.util.List;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.dto.SeriesResponse;
import org.fr.pinyin.dto.SeriesSearchRequest;
import org.fr.pinyin.mapper.CopyDtoMapper;
import org.fr.pinyin.mapper.CopyMapper;
import org.fr.pinyin.repository.CopyRepository;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SeriesService {

    private static final Limit MAXIMUM_RESULTS = Limit.of(20);

    private final CopyRepository repository;
    private final CopyMapper mapper;
    private final CopyDtoMapper dtoMapper;

    public SeriesService(CopyRepository repository, CopyMapper mapper, CopyDtoMapper dtoMapper) {
        this.repository = repository;
        this.mapper = mapper;
        this.dtoMapper = dtoMapper;
    }

    /** Each series is described by its most recently registered copy. */
    @Transactional(readOnly = true)
    public List<SeriesResponse> search(SeriesSearchRequest request) {
        String pattern = LikePattern.containing(SearchText.normalize(request.query()));
        return repository.findLatestOfEachSeries(pattern, MAXIMUM_RESULTS).stream()
                .map(mapper::toDomain)
                .map(dtoMapper::toSeries)
                .toList();
    }
}
