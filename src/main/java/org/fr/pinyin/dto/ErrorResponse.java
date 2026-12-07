package org.fr.pinyin.dto;

import java.util.List;

public record ErrorResponse(String message, List<InvalidField> fields) {

    public record InvalidField(String field, String message) {
    }
}
