package org.fr.pinyin.service;

import org.fr.pinyin.domain.Copy;
import org.fr.pinyin.domain.CoverImage;
import org.fr.pinyin.exception.CopyNotFoundException;
import org.fr.pinyin.exception.CopyRemovedException;
import org.fr.pinyin.exception.CoverNotFoundException;
import org.fr.pinyin.exception.InvalidFieldException;
import org.fr.pinyin.mapper.CopyMapper;
import org.fr.pinyin.repository.CopyRemovalRepository;
import org.fr.pinyin.repository.CopyRepository;
import org.fr.pinyin.repository.CoverFiles;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** The pictures of the covers of the copies. */
@Service
public class CoverService {

    private final CopyRepository copies;
    private final CopyRemovalRepository removals;
    private final CopyMapper mapper;
    private final CoverFiles files;
    private final CoverColorExtractor colors;

    public CoverService(CopyRepository copies, CopyRemovalRepository removals, CopyMapper mapper,
            CoverFiles files, CoverColorExtractor colors) {
        this.copies = copies;
        this.removals = removals;
        this.mapper = mapper;
        this.files = files;
        this.colors = colors;
    }

    @Transactional(readOnly = true)
    public CoverImage find(Integer copyId) {
        String name = load(copyId).getEdition().getCoverPath();
        if (name == null) {
            throw new CoverNotFoundException(copyId);
        }
        return files.find(name).orElseThrow(() -> new CoverNotFoundException(copyId));
    }

    @Transactional
    public void replace(Integer copyId, byte[] content) {
        Copy copy = loadInCollection(copyId);
        CoverImage cover = toCover(content);
        change(copy, files.save(cover), colors.extract(cover).orElse(null));
    }

    @Transactional
    public void remove(Integer copyId) {
        change(loadInCollection(copyId), null, null);
    }

    private void change(Copy copy, String name, String color) {
        String previous = copy.getEdition().getCoverPath();
        copy.getEdition().useCover(name, color);
        copies.save(mapper.toEntity(copy));
        if (previous != null) {
            deleteAfterCommit(previous);
        }
    }

    /** The old picture goes only when the database no longer points to it. */
    private void deleteAfterCommit(String name) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                files.delete(name);
            }
        });
    }

    private CoverImage toCover(byte[] content) {
        try {
            return new CoverImage(content);
        } catch (IllegalArgumentException invalid) {
            throw new InvalidFieldException("cover", invalid.getMessage());
        }
    }

    private Copy loadInCollection(Integer copyId) {
        Copy copy = load(copyId);
        if (removals.existsByCopyIdAndRestoredAtIsNull(copyId)) {
            throw new CopyRemovedException(copyId);
        }
        return copy;
    }

    private Copy load(Integer copyId) {
        return copies.findById(copyId)
                .map(mapper::toDomain)
                .orElseThrow(() -> new CopyNotFoundException(copyId));
    }
}
