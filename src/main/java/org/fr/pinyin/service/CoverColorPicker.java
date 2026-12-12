package org.fr.pinyin.service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.fr.pinyin.domain.CoverPalette;
import org.fr.pinyin.entity.CoverToneEntity;
import org.fr.pinyin.repository.CoverToneRepository;
import org.springframework.stereotype.Component;

/** Draws the color of the default cover among the tones of the user. */
@Component
public class CoverColorPicker {

    private final CoverToneRepository tones;

    public CoverColorPicker(CoverToneRepository tones) {
        this.tones = tones;
    }

    /** The tones in use, in the order of the palette. */
    public List<String> tones() {
        Set<String> chosen = tones.findAll().stream().map(CoverToneEntity::getColor).collect(Collectors.toSet());
        List<String> inUse = CoverPalette.AVAILABLE.stream().filter(chosen::contains).toList();
        return inUse.isEmpty() ? CoverPalette.ORIGINAL : inUse;
    }

    public String pick() {
        List<String> inUse = tones();
        return inUse.get(ThreadLocalRandom.current().nextInt(inUse.size()));
    }
}
