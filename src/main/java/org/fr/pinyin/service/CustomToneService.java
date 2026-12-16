package org.fr.pinyin.service;

import java.util.Locale;
import org.fr.pinyin.domain.CoverPalette;
import org.fr.pinyin.dto.CustomToneListRequest;
import org.fr.pinyin.dto.CustomTonePageResponse;
import org.fr.pinyin.dto.CustomToneRequest;
import org.fr.pinyin.dto.CustomToneResponse;
import org.fr.pinyin.entity.CustomToneEntity;
import org.fr.pinyin.exception.CustomToneNotFoundException;
import org.fr.pinyin.exception.InvalidFieldException;
import org.fr.pinyin.repository.CoverToneRepository;
import org.fr.pinyin.repository.CustomToneRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The tones the user keeps, to be chosen for the covers like those of the palette. */
@Service
@Transactional
public class CustomToneService {

    private final CustomToneRepository customTones;
    private final CoverToneRepository chosenTones;

    public CustomToneService(CustomToneRepository customTones, CoverToneRepository chosenTones) {
        this.customTones = customTones;
        this.chosenTones = chosenTones;
    }

    /** In the order they were saved. */
    @Transactional(readOnly = true)
    public CustomTonePageResponse find(CustomToneListRequest request) {
        Page<CustomToneEntity> page = customTones.findAll(
                PageRequest.of(request.page(), request.size(), Sort.by("id")));
        return new CustomTonePageResponse(page.map(CustomToneResponse::from).getContent(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    /** Saving a tone again gives back the one already kept. */
    public CustomToneResponse save(CustomToneRequest request) {
        String color = request.color().toUpperCase(Locale.ROOT);
        if (CoverPalette.AVAILABLE.contains(color)) {
            throw new InvalidFieldException("color", "Esse tom já está na paleta.");
        }
        CustomToneEntity tone = customTones.findByColor(color)
                .orElseGet(() -> customTones.save(new CustomToneEntity(color)));
        return CustomToneResponse.from(tone);
    }

    /** The books drawn with the tone keep their color. */
    public void delete(Integer id) {
        CustomToneEntity tone = customTones.findById(id).orElseThrow(() -> new CustomToneNotFoundException(id));
        chosenTones.deleteById(tone.getColor());
        customTones.delete(tone);
    }
}
