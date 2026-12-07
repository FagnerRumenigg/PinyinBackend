package org.fr.pinyin.mapper;

import org.fr.pinyin.domain.Copy;
import org.fr.pinyin.entity.CopyEntity;
import org.springframework.stereotype.Component;

@Component
public class CopyMapper {

    private final EditionMapper editionMapper;

    public CopyMapper(EditionMapper editionMapper) {
        this.editionMapper = editionMapper;
    }

    public CopyEntity toEntity(Copy copy) {
        CopyEntity entity = new CopyEntity();
        entity.setId(copy.getId());
        entity.setEdition(editionMapper.toEntity(copy.getEdition()));
        entity.setAcquiredOn(copy.getAcquiredOn());
        entity.setNotes(copy.getNotes());
        entity.setCreatedAt(copy.getCreatedAt());
        return entity;
    }

    public Copy toDomain(CopyEntity entity) {
        Copy copy = new Copy(entity.getId(), editionMapper.toDomain(entity.getEdition()), entity.getCreatedAt());
        copy.recordAcquisition(entity.getAcquiredOn());
        copy.annotate(entity.getNotes());
        return copy;
    }
}
