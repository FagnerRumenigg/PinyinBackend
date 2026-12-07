package org.fr.pinyin.library;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class IsbnConverter implements AttributeConverter<Isbn, String> {

    @Override
    public String convertToDatabaseColumn(Isbn attribute) {
        return attribute == null ? null : attribute.value();
    }

    @Override
    public Isbn convertToEntityAttribute(String column) {
        return column == null ? null : new Isbn(column);
    }
}
