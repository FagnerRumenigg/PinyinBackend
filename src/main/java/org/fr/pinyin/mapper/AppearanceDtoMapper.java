package org.fr.pinyin.mapper;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.fr.pinyin.domain.Animation;
import org.fr.pinyin.domain.Appearance;
import org.fr.pinyin.domain.ButtonStyle;
import org.fr.pinyin.domain.ColorScheme;
import org.fr.pinyin.domain.ColorToken;
import org.fr.pinyin.domain.NamedChoice;
import org.fr.pinyin.domain.ThemePreference;
import org.fr.pinyin.dto.AppearanceRequest;
import org.fr.pinyin.dto.AppearanceResponse;
import org.fr.pinyin.exception.InvalidFieldException;
import org.springframework.stereotype.Component;

@Component
public class AppearanceDtoMapper {

    public Appearance toDomain(AppearanceRequest request) {
        return new Appearance(
                request.look(),
                chosen(ThemePreference.class, "theme", request.theme()),
                chosen(ButtonStyle.class, "buttonStyle", request.buttonStyle()),
                request.titleFont(),
                request.bodyFont(),
                stillAnimations(request),
                colors(request));
    }

    public AppearanceResponse toResponse(Appearance appearance) {
        Map<String, Map<String, String>> colors = new LinkedHashMap<>();
        appearance.colors().forEach((scheme, tokens) -> {
            Map<String, String> byName = new LinkedHashMap<>();
            tokens.forEach((token, color) -> byName.put(token.value(), color));
            colors.put(scheme.value(), byName);
        });
        return new AppearanceResponse(
                appearance.look(),
                appearance.theme().value(),
                appearance.buttonStyle().value(),
                appearance.titleFont(),
                appearance.bodyFont(),
                appearance.stillAnimations().stream().map(Animation::value).toList(),
                colors);
    }

    private Set<Animation> stillAnimations(AppearanceRequest request) {
        Set<Animation> animations = EnumSet.noneOf(Animation.class);
        request.stillAnimations().forEach(name -> animations.add(chosen(Animation.class, "stillAnimations", name)));
        return animations;
    }

    private Map<ColorScheme, Map<ColorToken, String>> colors(AppearanceRequest request) {
        Map<ColorScheme, Map<ColorToken, String>> colors = new EnumMap<>(ColorScheme.class);
        request.colors().forEach((schemeName, byName) -> {
            ColorScheme scheme = chosen(ColorScheme.class, "colors", schemeName);
            Map<ColorToken, String> tokens = new EnumMap<>(ColorToken.class);
            byName.forEach((tokenName, color) ->
                    tokens.put(chosen(ColorToken.class, "colors." + schemeName, tokenName), color));
            colors.put(scheme, tokens);
        });
        return colors;
    }

    private <E extends Enum<E> & NamedChoice> E chosen(Class<E> options, String field, String value) {
        return NamedChoice.find(options, value)
                .orElseThrow(() -> new InvalidFieldException(field, "Escolha uma das opções oferecidas."));
    }
}
