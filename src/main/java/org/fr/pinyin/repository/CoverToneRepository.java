package org.fr.pinyin.repository;

import org.fr.pinyin.entity.CoverToneEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoverToneRepository extends JpaRepository<CoverToneEntity, String> {
}
