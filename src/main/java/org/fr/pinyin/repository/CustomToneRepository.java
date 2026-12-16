package org.fr.pinyin.repository;

import java.util.Optional;
import org.fr.pinyin.entity.CustomToneEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomToneRepository extends JpaRepository<CustomToneEntity, Integer> {

    Optional<CustomToneEntity> findByColor(String color);

    boolean existsByColor(String color);
}
