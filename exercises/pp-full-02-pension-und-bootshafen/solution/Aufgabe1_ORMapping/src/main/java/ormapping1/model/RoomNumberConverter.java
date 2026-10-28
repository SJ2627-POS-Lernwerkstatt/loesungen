package ormapping1.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class RoomNumberConverter implements AttributeConverter<RoomNumber, String> {

    @Override
    public String convertToDatabaseColumn(RoomNumber attribute) {
        return attribute == null ? null : attribute.value();
    }

    @Override
    public RoomNumber convertToEntityAttribute(String dbData) {
        return dbData == null ? null : new RoomNumber(dbData);
    }
}
