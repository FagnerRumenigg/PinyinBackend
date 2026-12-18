package org.fr.pinyin.domain;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * How the user wants the application to look: the style it starts from, the fonts and the colors
 * changed over it. The colors are kept apart for the light and for the dark scheme.
 *
 * @param look the style the colors start from, such as "lavender"
 * @param stillAnimations the animations the user turned off
 * @param colors the colors changed by the user, as #RRGGBB; the others are the ones of the style
 */
public record Appearance(
        String look,
        ThemePreference theme,
        ButtonStyle buttonStyle,
        String titleFont,
        String bodyFont,
        Set<Animation> stillAnimations,
        Map<ColorScheme, Map<ColorToken, String>> colors) {

    private static final String STANDARD_LOOK = "lavender";

    private static final String STANDARD_FONT = "source-serif-4";

    public Appearance {
        look = Require.text(look, "O estilo é obrigatório.");
        theme = Require.present(theme, "O tema é obrigatório.");
        buttonStyle = Require.present(buttonStyle, "O estilo dos botões é obrigatório.");
        titleFont = Require.text(titleFont, "A fonte dos títulos é obrigatória.");
        bodyFont = Require.text(bodyFont, "A fonte do texto é obrigatória.");
        stillAnimations = copyOfAnimations(Require.present(stillAnimations, "As animações são obrigatórias."));
        colors = copyOfColors(Require.present(colors, "As cores são obrigatórias."));
    }

    /** What the application looks like until the user changes it. */
    public static Appearance standard() {
        return new Appearance(STANDARD_LOOK, ThemePreference.SYSTEM, ButtonStyle.TEXT, STANDARD_FONT,
                STANDARD_FONT, EnumSet.noneOf(Animation.class), Map.of());
    }

    private static Set<Animation> copyOfAnimations(Set<Animation> animations) {
        Set<Animation> copy = EnumSet.noneOf(Animation.class);
        copy.addAll(animations);
        return Collections.unmodifiableSet(copy);
    }

    /** Every scheme is present, so that the screen does not have to ask whether it is. */
    private static Map<ColorScheme, Map<ColorToken, String>> copyOfColors(
            Map<ColorScheme, Map<ColorToken, String>> chosen) {
        Map<ColorScheme, Map<ColorToken, String>> copy = new EnumMap<>(ColorScheme.class);
        for (ColorScheme scheme : ColorScheme.values()) {
            Map<ColorToken, String> tokens = new EnumMap<>(ColorToken.class);
            chosen.getOrDefault(scheme, Map.of()).forEach((token, color) ->
                    tokens.put(token, Require.color(color, "Informe a cor no formato #RRGGBB.")));
            copy.put(scheme, Collections.unmodifiableMap(tokens));
        }
        return Collections.unmodifiableMap(copy);
    }
}
