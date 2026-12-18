package org.fr.pinyin.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.EnumSet;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AppearanceTest {

    private static Appearance withColors(Map<ColorScheme, Map<ColorToken, String>> colors) {
        return new Appearance("lavender", ThemePreference.DARK, ButtonStyle.ICONS, "source-serif-4", "inter",
                EnumSet.of(Animation.ARRIVAL), colors);
    }

    @Test
    void startsWithTheLavenderStyleFollowingTheSystemAndNoChangedColor() {
        Appearance standard = Appearance.standard();

        assertThat(standard.look()).isEqualTo("lavender");
        assertThat(standard.theme()).isEqualTo(ThemePreference.SYSTEM);
        assertThat(standard.buttonStyle()).isEqualTo(ButtonStyle.TEXT);
        assertThat(standard.stillAnimations()).isEmpty();
        assertThat(standard.colors().get(ColorScheme.LIGHT)).isEmpty();
        assertThat(standard.colors().get(ColorScheme.DARK)).isEmpty();
    }

    @Test
    void keepsTheColorsOfEachSchemeApartAndInCapitals() {
        Appearance appearance = withColors(Map.of(
                ColorScheme.LIGHT, Map.of(ColorToken.PRIMARY, "#a1b2c3"),
                ColorScheme.DARK, Map.of(ColorToken.PRIMARY, "#112233")));

        assertThat(appearance.colors().get(ColorScheme.LIGHT)).containsEntry(ColorToken.PRIMARY, "#A1B2C3");
        assertThat(appearance.colors().get(ColorScheme.DARK)).containsEntry(ColorToken.PRIMARY, "#112233");
    }

    @Test
    void hasEverySchemeEvenWhenOnlyOneWasChanged() {
        Appearance appearance = withColors(Map.of(ColorScheme.DARK, Map.of(ColorToken.TEXT, "#FFFFFF")));

        assertThat(appearance.colors()).containsOnlyKeys(ColorScheme.LIGHT, ColorScheme.DARK);
        assertThat(appearance.colors().get(ColorScheme.LIGHT)).isEmpty();
    }

    @Test
    void refusesWhatIsNotAColor() {
        assertThatThrownBy(() -> withColors(Map.of(ColorScheme.LIGHT, Map.of(ColorToken.PRIMARY, "azul"))))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> withColors(Map.of(ColorScheme.LIGHT, Map.of(ColorToken.PRIMARY, "#FFF"))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void refusesABlankStyleOrFont() {
        assertThatThrownBy(() -> new Appearance(" ", ThemePreference.SYSTEM, ButtonStyle.TEXT, "a", "b",
                EnumSet.noneOf(Animation.class), Map.of())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Appearance("lavender", ThemePreference.SYSTEM, ButtonStyle.TEXT, "", "b",
                EnumSet.noneOf(Animation.class), Map.of())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void namesTheChoicesInLowercaseWithHyphens() {
        assertThat(ColorToken.MASTHEAD_CURRENT_TEXT.value()).isEqualTo("masthead-current-text");
        assertThat(ThemePreference.SYSTEM.value()).isEqualTo("system");
    }
}
