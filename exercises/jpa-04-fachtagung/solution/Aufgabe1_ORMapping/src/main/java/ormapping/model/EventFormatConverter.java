package ormapping.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class EventFormatConverter implements AttributeConverter<EventFormat, String> {

    @Override
    public String convertToDatabaseColumn(EventFormat format) {
        return format == null ? null : format.getCode();
    }

    @Override
    public EventFormat convertToEntityAttribute(String code) {
        return code == null ? null : EventFormat.fromCode(code);
    }
}
