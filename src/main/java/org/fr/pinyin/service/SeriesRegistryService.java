package org.fr.pinyin.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.fr.pinyin.domain.Copy;
import org.fr.pinyin.domain.Edition;
import org.fr.pinyin.domain.EditionDetails;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.domain.Work;
import org.fr.pinyin.dto.RegistryPageResponse;
import org.fr.pinyin.dto.RegistrySearchRequest;
import org.fr.pinyin.dto.SeriesSummaryResponse;
import org.fr.pinyin.dto.SeriesUpdateRequest;
import org.fr.pinyin.entity.CopyEntity;
import org.fr.pinyin.exception.NameNotFoundException;
import org.fr.pinyin.mapper.CopyMapper;
import org.fr.pinyin.repository.CopyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The series as a whole: what is done here is done to all of their volumes. */
@Service
public class SeriesRegistryService {

    private final CopyRepository repository;
    private final CopyMapper mapper;
    private final CopyDeletionService deletion;

    public SeriesRegistryService(CopyRepository repository, CopyMapper mapper, CopyDeletionService deletion) {
        this.repository = repository;
        this.mapper = mapper;
        this.deletion = deletion;
    }

    @Transactional(readOnly = true)
    public RegistryPageResponse<SeriesSummaryResponse> list(RegistrySearchRequest request) {
        Map<String, List<CopyEntity>> series = repository.findAllInSeries().stream()
                .collect(Collectors.groupingBy(
                        copy -> copy.getEdition().getSearchSeries(), LinkedHashMap::new, Collectors.toList()));
        List<SeriesSummaryResponse> summaries = series.values().stream().map(this::summarize).toList();
        return Registry.page(summaries, SeriesSummaryResponse::name, request);
    }

    @Transactional
    public void update(String name, SeriesUpdateRequest request) {
        List<CopyEntity> volumes = volumesOf(name);
        boolean isTaken = !repository.findBySeries(SearchText.normalize(request.name())).isEmpty();
        Registry.requireConfirmedMerge(name, request.name(), isTaken, request.merge());
        SeriesSummaryResponse before = summarize(volumes);
        List<Copy> changed = volumes.stream().map(mapper::toDomain).toList();
        changed.forEach(volume -> {
            change(volume, before, request);
            repository.save(mapper.toEntity(volume));
        });
    }

    @Transactional
    public void delete(String name) {
        deletion.delete(volumesOf(name).stream().map(CopyEntity::getId).toList());
    }

    private List<CopyEntity> volumesOf(String name) {
        List<CopyEntity> volumes = repository.findBySeries(SearchText.normalize(name));
        if (volumes.isEmpty()) {
            throw new NameNotFoundException(name);
        }
        return volumes;
    }

    /** The volumes come in the order they were registered: the last one describes the series. */
    private SeriesSummaryResponse summarize(List<CopyEntity> volumes) {
        Edition edition = mapper.toDomain(volumes.getLast()).getEdition();
        Work work = edition.getWork();
        return new SeriesSummaryResponse(
                edition.getDetails().series(), work.getAuthors(), work.getType(),
                edition.getDetails().publisher(), volumes.size());
    }

    /** What a volume has of its own stays, unless that very field was changed. */
    private void change(Copy volume, SeriesSummaryResponse before, SeriesUpdateRequest after) {
        Work work = volume.getEdition().getWork();
        if (!after.authors().equals(before.authors())) {
            work.creditTo(after.authors());
        }
        if (after.type() != before.type()) {
            work.classifyAs(after.type());
        }
        EditionDetails details = volume.getEdition().getDetails();
        boolean isRenamed = !after.name().equals(before.name());
        // A volume titled as the series follows its name
        if (isRenamed && Registry.isSameName(work.getTitle(), before.name())) {
            work.rename(after.name());
        }
        String series = isRenamed ? after.name() : details.series();
        String publisher = Objects.equals(after.publisher(), before.publisher())
                ? details.publisher()
                : after.publisher();
        volume.getEdition().describe(new EditionDetails(publisher, details.isbn(), series, details.volume()));
    }
}
