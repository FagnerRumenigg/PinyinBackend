package org.fr.pinyin.service;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.fr.pinyin.entity.CopyEntity;
import org.fr.pinyin.entity.EditionEntity;
import org.fr.pinyin.entity.WorkEntity;
import org.fr.pinyin.exception.CopyNotFoundException;
import org.fr.pinyin.repository.CollectionPlacementRepository;
import org.fr.pinyin.repository.CopyRemovalRepository;
import org.fr.pinyin.repository.CopyRepository;
import org.fr.pinyin.repository.CoverFiles;
import org.fr.pinyin.repository.EditionRepository;
import org.fr.pinyin.repository.LoanRepository;
import org.fr.pinyin.repository.WishRepository;
import org.fr.pinyin.repository.WorkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Deletes copies for good, with everything that is only about them: place on a shelf or in a
 * collection, loans, removals and picture. To keep the history, a copy is removed instead.
 */
@Service
public class CopyDeletionService {

    private final CopyRepository copies;
    private final EditionRepository editions;
    private final WorkRepository works;
    private final LoanRepository loans;
    private final CopyRemovalRepository removals;
    private final CollectionPlacementRepository collectionPlacements;
    private final WishRepository wishes;
    private final ShelfService shelves;
    private final CoverFiles covers;

    public CopyDeletionService(CopyRepository copies, EditionRepository editions, WorkRepository works,
            LoanRepository loans, CopyRemovalRepository removals,
            CollectionPlacementRepository collectionPlacements, WishRepository wishes, ShelfService shelves,
            CoverFiles covers) {
        this.copies = copies;
        this.editions = editions;
        this.works = works;
        this.loans = loans;
        this.removals = removals;
        this.collectionPlacements = collectionPlacements;
        this.wishes = wishes;
        this.shelves = shelves;
        this.covers = covers;
    }

    /** All of them or none: an unknown copy stops the deletion. */
    @Transactional
    public void delete(Collection<Integer> copyIds) {
        Set<Integer> ids = new LinkedHashSet<>(copyIds);
        ids.forEach(this::requireCopy);
        shelves.takeOffShelves(ids);
        loans.deleteOfCopies(ids);
        removals.deleteOfCopies(ids);
        collectionPlacements.deleteOfCopies(ids);
        // A wish that had become one of these copies is wished again
        wishes.reopenFulfilledBy(ids);
        deleteWithEditionsAndWorks(copies.findAllById(ids));
    }

    private void requireCopy(Integer id) {
        if (!copies.existsById(id)) {
            throw new CopyNotFoundException(id);
        }
    }

    private void deleteWithEditionsAndWorks(List<CopyEntity> doomed) {
        List<EditionEntity> theirEditions = doomed.stream().map(CopyEntity::getEdition).distinct().toList();
        List<WorkEntity> theirWorks = theirEditions.stream().map(EditionEntity::getWork).distinct().toList();
        List<String> pictures = theirEditions.stream()
                .map(EditionEntity::getCoverPath)
                .filter(Objects::nonNull)
                .toList();

        copies.deleteAll(doomed);
        copies.flush();
        editions.deleteAll(theirEditions.stream()
                .filter(edition -> !copies.existsByEditionId(edition.getId()))
                .toList());
        editions.flush();
        works.deleteAll(theirWorks.stream()
                .filter(work -> !editions.existsByWorkId(work.getId()))
                .toList());
        pictures.forEach(covers::deleteAfterCommit);
    }
}
