package org.fr.pinyin.mapper;

import org.fr.pinyin.domain.Removal;
import org.fr.pinyin.dto.RemovalRequest;
import org.fr.pinyin.dto.RemovalResponse;
import org.springframework.stereotype.Component;

@Component
public class RemovalDtoMapper {

    public Removal toDomain(RemovalRequest request) {
        return new Removal(request.removedOn(), request.reason(), request.note());
    }

    public RemovalResponse toResponse(Removal removal) {
        return new RemovalResponse(removal.getRemovedOn(), removal.getReason(), removal.getNote());
    }
}
