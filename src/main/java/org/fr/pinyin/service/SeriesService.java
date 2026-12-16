package org.fr.pinyin.service;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.domain.SeriesKey;
import org.fr.pinyin.domain.SeriesVolumes;
import org.fr.pinyin.dto.SeriesRegistrationRequest;
import org.fr.pinyin.dto.SeriesRegistrationResponse;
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
    private final CopyService copies;
    private final CoverColorPicker coverColorPicker;

    public SeriesService(CopyRepository repository, CopyMapper mapper, CopyDtoMapper dtoMapper,
            CopyService copies, CoverColorPicker coverColorPicker) {
        this.repository = repository;
        this.mapper = mapper;
        this.dtoMapper = dtoMapper;
        this.copies = copies;
        this.coverColorPicker = coverColorPicker;
    }

    /** Registers the volumes that are missing, all of them or none, with the same color. */
    @Transactional
    public SeriesRegistrationResponse register(SeriesRegistrationRequest request) {
        SeriesVolumes volumes = new SeriesVolumes(request.volumes());
        SeriesKey series = request.seriesKey().normalized();
        Set<Integer> owned = repository.findVolumesOfSeries(
                series.name(), Objects.toString(series.editionName(), ""), volumes.total());
        List<Integer> missing = volumes.missingFrom(owned);
        String color = coverColorPicker.pick();
        missing.forEach(volume -> copies.register(request.toCopy(volume), color));
        return new SeriesRegistrationResponse(missing.size(), owned.stream().sorted().toList());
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
