package org.fr.pinyin.service;

import org.fr.pinyin.entity.EditionEntity;
import org.fr.pinyin.repository.CoverFiles;
import org.fr.pinyin.repository.EditionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Gives a color to the covers saved before the colors were taken from the pictures. */
@Component
public class CoverColorBackfill implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(CoverColorBackfill.class);

    private final EditionRepository editions;
    private final CoverFiles files;
    private final CoverColorExtractor colors;

    public CoverColorBackfill(EditionRepository editions, CoverFiles files, CoverColorExtractor colors) {
        this.editions = editions;
        this.files = files;
        this.colors = colors;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        editions.findByCoverPathIsNotNullAndCoverColorIsNull().forEach(this::paint);
    }

    /** A picture that fails only keeps its edition without a color; the application starts anyway. */
    private void paint(EditionEntity edition) {
        try {
            files.find(edition.getCoverPath())
                    .flatMap(colors::extract)
                    .ifPresent(edition::setCoverColor);
        } catch (RuntimeException failure) {
            LOG.warn("Não foi possível tirar a cor da capa {}", edition.getCoverPath(), failure);
        }
    }
}
