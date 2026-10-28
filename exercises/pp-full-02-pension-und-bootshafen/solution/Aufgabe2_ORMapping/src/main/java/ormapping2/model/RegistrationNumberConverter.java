package ormapping2.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class RegistrationNumberConverter implements AttributeConverter<RegistrationNumber, String> {

    @Override
    public String convertToDatabaseColumn(RegistrationNumber attribute) {
        return attribute == null ? null : attribute.value();
    }

    @Override
    public RegistrationNumber convertToEntityAttribute(String dbData) {
        return dbData == null ? null : new RegistrationNumber(dbData);
    }
}
