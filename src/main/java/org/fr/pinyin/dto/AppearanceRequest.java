package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import java.util.Map;

/**
 * The whole look the user chose; it replaces the one saved. The colors are written as #RRGGBB, by scheme
 * ("light" or "dark") and by the name of the color, such as "masthead-text".
 */
public record AppearanceRequest(
        @NotNull(message = "Informe o estilo.")
        @Pattern(regexp = "[a-z0-9-]{1,40}", message = "Informe o estilo com letras minúsculas, números e hífens.")
        String look,
        @NotNull(message = "Informe o tema.") String theme,
        @NotNull(message = "Informe o estilo dos botões.") String buttonStyle,
        @NotNull(message = "Informe a fonte dos títulos.")
        @Pattern(regexp = "[a-z0-9-]{1,40}", message = "Informe a fonte com letras minúsculas, números e hífens.")
        String titleFont,
        @NotNull(message = "Informe a fonte do texto.")
        @Pattern(regexp = "[a-z0-9-]{1,40}", message = "Informe a fonte com letras minúsculas, números e hífens.")
        String bodyFont,
        @NotNull(message = "Informe as animações desligadas.")
        List<@NotNull(message = "Animação inválida.") String> stillAnimations,
        @NotNull(message = "Informe as cores.")
        Map<@NotNull String, Map<@NotNull String,
                @NotNull(message = "Informe a cor no formato #RRGGBB.")
                @Pattern(regexp = "#[0-9A-Fa-f]{6}", message = "Informe a cor no formato #RRGGBB.") String>> colors) {
}
