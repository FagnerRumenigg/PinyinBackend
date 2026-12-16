package org.fr.pinyin.dto;

import org.fr.pinyin.entity.CustomToneEntity;

public record CustomToneResponse(Integer id, String color) {

    public static CustomToneResponse from(CustomToneEntity tone) {
        return new CustomToneResponse(tone.getId(), tone.getColor());
    }
}
