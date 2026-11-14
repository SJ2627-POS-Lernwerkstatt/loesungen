package ormapping.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class BookingCodeConverter implements AttributeConverter<BookingCode, String> {

    @Override
    public String convertToDatabaseColumn(BookingCode attribute) {
        return attribute == null ? null : attribute.value();
    }

    @Override
    public BookingCode convertToEntityAttribute(String dbData) {
        return dbData == null ? null : new BookingCode(dbData);
    }
}
