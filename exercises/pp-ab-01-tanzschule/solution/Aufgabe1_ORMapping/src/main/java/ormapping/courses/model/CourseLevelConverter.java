package ormapping.courses.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class CourseLevelConverter implements AttributeConverter<CourseLevel, String> {

    @Override
    public String convertToDatabaseColumn(CourseLevel attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public CourseLevel convertToEntityAttribute(String dbData) {
        return dbData == null ? null : CourseLevel.fromCode(dbData);
    }
}
