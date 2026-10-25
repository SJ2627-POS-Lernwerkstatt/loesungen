package ormapping.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ServiceLevelConverter implements AttributeConverter<ServiceLevel, String> {

    @Override
    public String convertToDatabaseColumn(ServiceLevel level) {
        return level == null ? null : level.getCode();
    }

    @Override
    public ServiceLevel convertToEntityAttribute(String code) {
        return code == null ? null : ServiceLevel.fromCode(code);
    }
}
