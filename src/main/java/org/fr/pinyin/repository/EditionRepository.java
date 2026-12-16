package org.fr.pinyin.repository;

import java.util.List;
import org.fr.pinyin.entity.EditionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EditionRepository extends JpaRepository<EditionEntity, Integer> {

    List<EditionEntity> findByCoverPathIsNotNullAndCoverColorIsNull();

    boolean existsByWorkId(Integer workId);
}
