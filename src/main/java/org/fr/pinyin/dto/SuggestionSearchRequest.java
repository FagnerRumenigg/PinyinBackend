package org.fr.pinyin.dto;

import jakarta.validation.constraints.NotNull;
import org.fr.pinyin.domain.SuggestionField;

/**
 * Query parameters of the suggestions.
 *
 * @param field which field is being typed
 * @param query part of the value; without it, the last values used are listed
 */
public record SuggestionSearchRequest(
        @NotNull(message = "Informe o campo.") SuggestionField field,
        String query) {

    public SuggestionSearchRequest {
        query = query == null ? "" : query.strip();
    }
}
