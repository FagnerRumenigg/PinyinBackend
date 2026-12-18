package org.fr.pinyin.repository;

import org.fr.pinyin.entity.AppearanceColorEntity;
import org.fr.pinyin.entity.AppearanceColorId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppearanceColorRepository extends JpaRepository<AppearanceColorEntity, AppearanceColorId> {
}
