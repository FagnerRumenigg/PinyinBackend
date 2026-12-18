package org.fr.pinyin.service;

import org.fr.pinyin.domain.Appearance;
import org.fr.pinyin.entity.AppearanceEntity;
import org.fr.pinyin.mapper.AppearanceMapper;
import org.fr.pinyin.repository.AppearanceColorRepository;
import org.fr.pinyin.repository.AppearanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AppearanceService {

    private final AppearanceRepository appearances;
    private final AppearanceColorRepository colors;
    private final AppearanceMapper mapper;

    public AppearanceService(AppearanceRepository appearances, AppearanceColorRepository colors,
            AppearanceMapper mapper) {
        this.appearances = appearances;
        this.colors = colors;
        this.mapper = mapper;
    }

    /** What the user saved, or the standard look while nothing was saved. */
    @Transactional(readOnly = true)
    public Appearance find() {
        return appearances.findById(AppearanceEntity.ONLY_ID)
                .map(entity -> mapper.toDomain(entity, colors.findAll()))
                .orElseGet(Appearance::standard);
    }

    /** The look saved replaces the one before it, colors included. */
    public Appearance save(Appearance appearance) {
        colors.deleteAllInBatch();
        appearances.save(mapper.toEntity(appearance));
        colors.saveAll(mapper.toColorEntities(appearance));
        return appearance;
    }

    /** Forgets every choice; the application goes back to the standard look. */
    public Appearance restoreStandard() {
        colors.deleteAllInBatch();
        appearances.deleteAll();
        return Appearance.standard();
    }
}
