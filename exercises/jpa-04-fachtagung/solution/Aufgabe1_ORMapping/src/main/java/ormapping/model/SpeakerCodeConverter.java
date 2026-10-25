package ormapping.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SpeakerCodeConverter implements AttributeConverter<SpeakerCode, String> {

    @Override
    public String convertToDatabaseColumn(SpeakerCode value) {
        return value == null ? null : value.value();
    }

    @Override
    public SpeakerCode convertToEntityAttribute(String value) {
        return value == null ? null : new SpeakerCode(value);
    }
}
