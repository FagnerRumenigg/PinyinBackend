package org.fr.pinyin.mapper;

import java.util.ArrayList;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.domain.Work;
import org.fr.pinyin.entity.WorkEntity;
import org.springframework.stereotype.Component;

@Component
public class WorkMapper {

    public WorkEntity toEntity(Work work) {
        WorkEntity entity = new WorkEntity();
        entity.setId(work.getId());
        entity.setTitle(work.getTitle());
        entity.setSearchTitle(SearchText.normalize(work.getTitle()));
        entity.setType(work.getType());
        entity.setAuthors(new ArrayList<>(work.getAuthors()));
        return entity;
    }

    public Work toDomain(WorkEntity entity) {
        Work work = new Work(entity.getId(), entity.getTitle());
        work.classifyAs(entity.getType());
        work.creditTo(entity.getAuthors());
        return work;
    }
}
