package org.fr.pinyin.dto;

import java.util.List;
import java.util.Map;

/** The look of the application; the colors are only the ones the user changed, by scheme and by name. */
public record AppearanceResponse(
        String look,
        String theme,
        String buttonStyle,
        String titleFont,
        String bodyFont,
        List<String> stillAnimations,
        Map<String, Map<String, String>> colors) {
}
