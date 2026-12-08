package com.server.loop.common.converter;

import com.server.loop.common.constant.DeltaDirection;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class DeltaDirectionConverter implements AttributeConverter<DeltaDirection, Integer> {

    @Override
    public Integer convertToDatabaseColumn(DeltaDirection attribute) {
        return attribute != null ? attribute.getValue() : null;
    }

    @Override
    public DeltaDirection convertToEntityAttribute(Integer dbData) {
        return dbData != null ? DeltaDirection.fromValue(dbData) : null;
    }
}
