package ormapping2.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Hibernate calls converters with null too, in both directions. */
@Converter(autoApply = true)
public class LicenseClassConverter implements AttributeConverter<LicenseClass, String> {

    @Override
    public String convertToDatabaseColumn(LicenseClass attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public LicenseClass convertToEntityAttribute(String dbData) {
        return dbData == null ? null : LicenseClass.fromCode(dbData);
    }
}
