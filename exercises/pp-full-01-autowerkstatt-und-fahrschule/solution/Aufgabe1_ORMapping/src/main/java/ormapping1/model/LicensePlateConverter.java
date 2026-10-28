package ormapping1.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class LicensePlateConverter implements AttributeConverter<LicensePlate, String> {

    @Override
    public String convertToDatabaseColumn(LicensePlate attribute) {
        return attribute == null ? null : attribute.value();
    }

    @Override
    public LicensePlate convertToEntityAttribute(String dbData) {
        return dbData == null ? null : new LicensePlate(dbData);
    }
}
