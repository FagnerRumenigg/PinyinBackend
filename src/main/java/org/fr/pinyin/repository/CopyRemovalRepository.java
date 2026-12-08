package org.fr.pinyin.repository;

import java.util.Optional;
import org.fr.pinyin.entity.CopyRemovalEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** An open removal is one whose copy was not restored: it is out of the collection. */
public interface CopyRemovalRepository extends JpaRepository<CopyRemovalEntity, Integer> {

    Optional<CopyRemovalEntity> findByCopyIdAndRestoredAtIsNull(Integer copyId);

    boolean existsByCopyIdAndRestoredAtIsNull(Integer copyId);
}
