package org.fr.pinyin.mapper;

import org.fr.pinyin.domain.Edition;
import org.fr.pinyin.domain.EditionDetails;
import org.fr.pinyin.domain.Isbn;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.domain.Volume;
import org.fr.pinyin.entity.EditionEntity;
import org.springframework.stereotype.Component;

@Component
public class EditionMapper {

    private final WorkMapper workMapper;

    public EditionMapper(WorkMapper workMapper) {
        this.workMapper = workMapper;
    }

    public EditionEntity toEntity(Edition edition) {
        EditionDetails details = edition.getDetails();
        EditionEntity entity = new EditionEntity();
        entity.setId(edition.getId());
        entity.setWork(workMapper.toEntity(edition.getWork()));
        entity.setPublisher(details.publisher());
        entity.setIsbn(details.isbn() == null ? null : details.isbn().value());
        entity.setSeries(details.series());
        entity.setSearchSeries(SearchText.normalize(details.series()));
        entity.setEditionName(details.editionName());
        entity.setSearchEditionName(SearchText.normalize(details.editionName()));
        entity.setVolume(details.volume().number());
        entity.setPages(details.pages());
        entity.setCoverPath(edition.getCoverPath());
        entity.setFallbackCoverColor(edition.getFallbackCoverColor());
        entity.setCoverColor(edition.getCoverColor());
        return entity;
    }

    public Edition toDomain(EditionEntity entity) {
        Edition edition = new Edition(
                entity.getId(), workMapper.toDomain(entity.getWork()), entity.getFallbackCoverColor());
        edition.describe(toDetails(entity));
        edition.useCover(entity.getCoverPath(), entity.getCoverColor());
        return edition;
    }

    private EditionDetails toDetails(EditionEntity entity) {
        Isbn isbn = entity.getIsbn() == null ? null : new Isbn(entity.getIsbn());
        return new EditionDetails(
                entity.getPublisher(),
                isbn,
                entity.getSeries(),
                entity.getEditionName(),
                new Volume(entity.getVolume()),
                entity.getPages());
    }
}
