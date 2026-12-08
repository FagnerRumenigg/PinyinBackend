package org.fr.pinyin.mapper;

import org.fr.pinyin.domain.Removal;
import org.fr.pinyin.entity.CopyEntity;
import org.fr.pinyin.entity.CopyRemovalEntity;
import org.springframework.stereotype.Component;

@Component
public class RemovalMapper {

    public CopyRemovalEntity toEntity(Removal removal, CopyEntity copy) {
        CopyRemovalEntity entity = new CopyRemovalEntity();
        entity.setId(removal.getId());
        entity.setCopy(copy);
        entity.setRemovedOn(removal.getRemovedOn());
        entity.setReason(removal.getReason());
        entity.setNote(removal.getNote());
        entity.setRestoredAt(removal.getRestoredAt());
        return entity;
    }

    public Removal toDomain(CopyRemovalEntity entity) {
        return new Removal(
                entity.getId(),
                entity.getRemovedOn(),
                entity.getReason(),
                entity.getNote(),
                entity.getRestoredAt());
    }
}
