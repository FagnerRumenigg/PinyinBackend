package org.fr.pinyin.mapper;

import java.math.BigDecimal;
import org.fr.pinyin.domain.Copy;
import org.fr.pinyin.entity.CopyEntity;
import org.springframework.stereotype.Component;

@Component
public class CopyMapper {

    private static final int CENT_PLACES = 2;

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
        entity.setCondition(copy.getCondition());
        entity.setLocation(copy.getLocation());
        entity.setPriceCents(toCents(copy.getPrice()));
        entity.setCreatedAt(copy.getCreatedAt());
        return entity;
    }

    public Copy toDomain(CopyEntity entity) {
        Copy copy = new Copy(entity.getId(), editionMapper.toDomain(entity.getEdition()), entity.getCreatedAt());
        copy.recordAcquisition(entity.getAcquiredOn());
        copy.annotate(entity.getNotes());
        copy.assess(entity.getCondition());
        copy.keepAt(entity.getLocation());
        copy.recordPrice(toPrice(entity.getPriceCents()));
        return copy;
    }

    private Integer toCents(BigDecimal price) {
        return price == null ? null : price.movePointRight(CENT_PLACES).intValueExact();
    }

    private BigDecimal toPrice(Integer cents) {
        return cents == null ? null : BigDecimal.valueOf(cents, CENT_PLACES);
    }
}
