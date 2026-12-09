package org.fr.pinyin.service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.fr.pinyin.dto.CollectionNameResponse;
import org.fr.pinyin.entity.CopyCollectionEntity;
import org.fr.pinyin.entity.CopyEntity;
import org.fr.pinyin.exception.InvalidFieldException;
import org.fr.pinyin.repository.CollectionRepository;
import org.fr.pinyin.repository.Membership;
import org.springframework.stereotype.Component;

/** The collections seen from the side of the copy. */
@Component
class CopyMembership {

    private final CollectionRepository collections;

    CopyMembership(CollectionRepository collections) {
        this.collections = collections;
    }

    /** Leaves the copy in exactly the chosen collections; without a choice, nothing changes. */
    void choose(CopyEntity copy, List<Integer> collectionIds) {
        if (collectionIds == null) {
            return;
        }
        List<CopyCollectionEntity> chosen = collections.findAllById(collectionIds);
        if (chosen.size() != Set.copyOf(collectionIds).size()) {
            throw new InvalidFieldException("collectionIds", "Coleção não encontrada.");
        }
        collections.findByCopyId(copy.getId()).forEach(collection -> collection.remove(copy));
        chosen.forEach(collection -> collection.add(copy));
    }

    /** The collections of each copy, in alphabetical order. */
    Map<Integer, List<CollectionNameResponse>> of(List<Integer> copyIds) {
        return collections.findMemberships(copyIds).stream().collect(Collectors.groupingBy(
                Membership::copyId,
                Collectors.mapping(
                        membership -> new CollectionNameResponse(
                                membership.collectionId(), membership.collectionName()),
                        Collectors.toList())));
    }

    List<CollectionNameResponse> of(Integer copyId) {
        return of(List.of(copyId)).getOrDefault(copyId, List.of());
    }
}
