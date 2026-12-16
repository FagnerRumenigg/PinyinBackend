package org.fr.pinyin.repository;

import org.fr.pinyin.entity.WorkEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkRepository extends JpaRepository<WorkEntity, Integer> {
}
