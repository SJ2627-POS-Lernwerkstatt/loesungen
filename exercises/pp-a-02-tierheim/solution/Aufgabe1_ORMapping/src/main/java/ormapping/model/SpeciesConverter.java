package ormapping.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SpeciesConverter implements AttributeConverter<Species, String> {

    @Override
    public String convertToDatabaseColumn(Species attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public Species convertToEntityAttribute(String dbData) {
        return dbData == null ? null : Species.fromCode(dbData);
    }
}
