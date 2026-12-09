package org.fr.pinyin.mapper;

import java.util.List;
import org.fr.pinyin.domain.CopyCollection;
import org.fr.pinyin.dto.CollectionRequest;
import org.fr.pinyin.dto.CollectionResponse;
import org.fr.pinyin.dto.CopySummaryResponse;
import org.springframework.stereotype.Component;

@Component
public class CollectionDtoMapper {

    public CopyCollection toDomain(CollectionRequest request) {
        CopyCollection collection = new CopyCollection(request.name());
        collection.describe(request.description());
        return collection;
    }

    public void apply(CollectionRequest request, CopyCollection collection) {
        collection.rename(request.name());
        collection.describe(request.description());
    }

    public CollectionResponse toResponse(CopyCollection collection, int copyCount, List<CopySummaryResponse> preview) {
        return new CollectionResponse(
                collection.getId(), collection.getName(), collection.getDescription(), copyCount, preview);
    }
}
