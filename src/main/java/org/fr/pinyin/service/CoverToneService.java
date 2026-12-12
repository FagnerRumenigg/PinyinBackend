package org.fr.pinyin.service;

import java.util.List;
import org.fr.pinyin.domain.CoverPalette;
import org.fr.pinyin.dto.CoverTonesRequest;
import org.fr.pinyin.dto.CoverTonesResponse;
import org.fr.pinyin.entity.CoverToneEntity;
import org.fr.pinyin.exception.InvalidFieldException;
import org.fr.pinyin.repository.CoverToneRepository;
import org.fr.pinyin.repository.EditionRepository;
import org.fr.pinyin.repository.WishRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CoverToneService {

    private final CoverToneRepository tones;
    private final CoverColorPicker picker;
    private final EditionRepository editions;
    private final WishRepository wishes;

    public CoverToneService(CoverToneRepository tones, CoverColorPicker picker, EditionRepository editions,
            WishRepository wishes) {
        this.tones = tones;
        this.picker = picker;
        this.editions = editions;
        this.wishes = wishes;
    }

    @Transactional(readOnly = true)
    public CoverTonesResponse find() {
        return new CoverTonesResponse(CoverPalette.AVAILABLE, picker.tones());
    }

    /** New books are drawn among these; the registered ones keep their color. */
    public CoverTonesResponse choose(CoverTonesRequest request) {
        List<String> selected = request.selected();
        if (!CoverPalette.AVAILABLE.containsAll(selected)) {
            throw new InvalidFieldException("selected", "Escolha apenas tons da paleta.");
        }
        tones.deleteAll(tones.findAll().stream()
                .filter(tone -> !selected.contains(tone.getColor()))
                .toList());
        tones.saveAll(selected.stream().distinct().map(CoverToneEntity::new).toList());
        return find();
    }

    /** Draws a color of the chosen tones again for every book already registered and every wish. */
    public void apply() {
        editions.findAll().forEach(edition -> edition.setFallbackCoverColor(picker.pick()));
        wishes.findAll().forEach(wish -> wish.setCoverColor(picker.pick()));
    }
}
