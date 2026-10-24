package ormapping.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class BikeTypeConverter implements AttributeConverter<BikeType, String> {

    @Override
    public String convertToDatabaseColumn(BikeType type) {
        return type == null ? null : type.getCode();
    }

    @Override
    public BikeType convertToEntityAttribute(String code) {
        return code == null ? null : BikeType.fromCode(code);
    }
}
