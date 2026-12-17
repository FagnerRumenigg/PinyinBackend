package org.fr.pinyin.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.fr.pinyin.domain.Copy;
import org.fr.pinyin.domain.Edition;
import org.fr.pinyin.domain.EditionDetails;
import org.fr.pinyin.domain.SeriesKey;
import org.fr.pinyin.domain.Work;
import org.fr.pinyin.dto.RegistryPageResponse;
import org.fr.pinyin.dto.RegistrySearchRequest;
import org.fr.pinyin.dto.SeriesSummaryResponse;
import org.fr.pinyin.dto.SeriesUpdateRequest;
import org.fr.pinyin.entity.CopyEntity;
import org.fr.pinyin.entity.EditionEntity;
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
        Map<SeriesKey, List<CopyEntity>> series = repository.findAllInSeries().stream()
                .collect(Collectors.groupingBy(this::keyOf, LinkedHashMap::new, Collectors.toList()));
        List<SeriesSummaryResponse> summaries = series.values().stream().map(this::summarize).toList();
        return Registry.page(
                summaries, summary -> new SeriesKey(summary.name(), summary.editionName()).label(), request);
    }

    @Transactional
    public void update(SeriesKey current, SeriesUpdateRequest request) {
        List<CopyEntity> volumes = volumesOf(current);
        SeriesKey target = new SeriesKey(request.name(), request.editionName());
        boolean isTaken = !target.isSameAs(current) && !matching(target).isEmpty();
        Registry.requireConfirmedMerge(current.label(), target.label(), isTaken, request.merge());
        SeriesSummaryResponse before = summarize(volumes);
        List<Copy> changed = volumes.stream().map(mapper::toDomain).toList();
        changed.forEach(volume -> {
            change(volume, before, request);
            repository.save(mapper.toEntity(volume));
        });
    }

    @Transactional
    public void delete(SeriesKey series) {
        deletion.delete(volumesOf(series).stream().map(CopyEntity::getId).toList());
    }

    private List<CopyEntity> volumesOf(SeriesKey series) {
        List<CopyEntity> volumes = matching(series);
        if (volumes.isEmpty()) {
            throw new NameNotFoundException(series.label());
        }
        return volumes;
    }

    private List<CopyEntity> matching(SeriesKey series) {
        SeriesKey wanted = series.normalized();
        return repository.findBySeries(wanted.name()).stream()
                .filter(copy -> keyOf(copy).equals(wanted))
                .toList();
    }

    /** The series of a volume, in the form used to compare. */
    private SeriesKey keyOf(CopyEntity copy) {
        EditionEntity edition = copy.getEdition();
        return new SeriesKey(edition.getSearchSeries(), edition.getSearchEditionName());
    }

    /** The volumes come in the order they were registered: the last one describes the series. */
    private SeriesSummaryResponse summarize(List<CopyEntity> volumes) {
        Edition edition = mapper.toDomain(volumes.getLast()).getEdition();
        Work work = edition.getWork();
        return new SeriesSummaryResponse(
                edition.getDetails().series(), edition.getDetails().editionName(), work.getAuthors(),
                work.getType(), edition.getDetails().publisher(), volumes.size());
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
        String editionName = Objects.equals(after.editionName(), before.editionName())
                ? details.editionName()
                : after.editionName();
        volume.getEdition().describe(
                new EditionDetails(publisher, details.isbn(), series, editionName, details.volume(),
                        details.pages()));
    }
}
