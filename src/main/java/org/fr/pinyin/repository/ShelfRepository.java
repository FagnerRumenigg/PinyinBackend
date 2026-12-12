package org.fr.pinyin.repository;

import org.fr.pinyin.entity.ShelfEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShelfRepository extends JpaRepository<ShelfEntity, Integer> {

    boolean existsBySearchName(String searchName);

    boolean existsBySearchNameAndIdNot(String searchName, Integer id);
}
