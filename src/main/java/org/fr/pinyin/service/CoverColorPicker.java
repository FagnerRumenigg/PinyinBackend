package org.fr.pinyin.service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.fr.pinyin.domain.CoverPalette;
import org.fr.pinyin.entity.CoverToneEntity;
import org.fr.pinyin.entity.CustomToneEntity;
import org.fr.pinyin.repository.CoverToneRepository;
import org.fr.pinyin.repository.CustomToneRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

/** Draws the color of the default cover among the tones of the user. */
@Component
public class CoverColorPicker {

    private final CoverToneRepository tones;

    private final CustomToneRepository customTones;

    public CoverColorPicker(CoverToneRepository tones, CustomToneRepository customTones) {
        this.tones = tones;
        this.customTones = customTones;
    }

    /** The tones in use: those of the palette in its order, then the saved ones. */
    public List<String> tones() {
        Set<String> chosen = tones.findAll().stream().map(CoverToneEntity::getColor).collect(Collectors.toSet());
        Stream<String> saved = customTones.findAll(Sort.by("id")).stream().map(CustomToneEntity::getColor);
        List<String> inUse = Stream.concat(CoverPalette.AVAILABLE.stream(), saved).filter(chosen::contains).toList();
        return inUse.isEmpty() ? CoverPalette.ORIGINAL : inUse;
    }

    public String pick() {
        List<String> inUse = tones();
        return inUse.get(ThreadLocalRandom.current().nextInt(inUse.size()));
    }
}
