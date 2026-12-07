package org.fr.pinyin.library;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class VolumeConverter implements AttributeConverter<Volume, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Volume attribute) {
        return attribute == null ? null : attribute.number();
    }

    @Override
    public Volume convertToEntityAttribute(Integer column) {
        return new Volume(column);
    }
}
