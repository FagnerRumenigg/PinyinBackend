package org.fr.pinyin.mapper;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.fr.pinyin.domain.Animation;
import org.fr.pinyin.domain.Appearance;
import org.fr.pinyin.domain.ButtonStyle;
import org.fr.pinyin.domain.ColorScheme;
import org.fr.pinyin.domain.ColorToken;
import org.fr.pinyin.domain.NamedChoice;
import org.fr.pinyin.domain.ThemePreference;
import org.fr.pinyin.entity.AppearanceColorEntity;
import org.fr.pinyin.entity.AppearanceEntity;
import org.springframework.stereotype.Component;

@Component
public class AppearanceMapper {

    private static final String SEPARATOR = " ";

    public AppearanceEntity toEntity(Appearance appearance) {
        return new AppearanceEntity(
                appearance.look(),
                appearance.theme().value(),
                appearance.buttonStyle().value(),
                appearance.titleFont(),
                appearance.bodyFont(),
                appearance.stillAnimations().stream().map(Animation::value).collect(Collectors.joining(SEPARATOR)));
    }

    public List<AppearanceColorEntity> toColorEntities(Appearance appearance) {
        return appearance.colors().entrySet().stream()
                .flatMap(scheme -> scheme.getValue().entrySet().stream().map(token ->
                        new AppearanceColorEntity(scheme.getKey().value(), token.getKey().value(), token.getValue())))
                .toList();
    }

    public Appearance toDomain(AppearanceEntity entity, List<AppearanceColorEntity> colors) {
        Map<ColorScheme, Map<ColorToken, String>> byScheme = new EnumMap<>(ColorScheme.class);
        colors.forEach(color -> byScheme
                .computeIfAbsent(stored(ColorScheme.class, color.getScheme()), scheme -> new EnumMap<>(ColorToken.class))
                .put(stored(ColorToken.class, color.getToken()), color.getColor()));
        return new Appearance(
                entity.getLook(),
                stored(ThemePreference.class, entity.getTheme()),
                stored(ButtonStyle.class, entity.getButtonStyle()),
                entity.getTitleFont(),
                entity.getBodyFont(),
                stillAnimations(entity.getStillAnimations()),
                byScheme);
    }

    private Set<Animation> stillAnimations(String names) {
        Set<Animation> animations = EnumSet.noneOf(Animation.class);
        Arrays.stream(names.split(SEPARATOR)).filter(name -> !name.isBlank())
                .forEach(name -> animations.add(stored(Animation.class, name)));
        return animations;
    }

    /** What the database holds was written by this application, so an unknown name is a defect. */
    private <E extends Enum<E> & NamedChoice> E stored(Class<E> options, String value) {
        return NamedChoice.find(options, value).orElseThrow(() ->
                new IllegalStateException("Valor de aparência desconhecido no banco: " + value));
    }
}
