package ormapping.courses;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import ormapping.courses.model.CourseLevel;
import ormapping.courses.model.CourseLevelConverter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CourseLevelConverterTest {

    private final CourseLevelConverter converter = new CourseLevelConverter();

    @ParameterizedTest
    @CsvSource({"BEGINNER, B", "INTERMEDIATE, I", "ADVANCED, A"})
    void verify_both_directions(CourseLevel level, String code) {
        assertThat(converter.convertToDatabaseColumn(level)).isEqualTo(code);
        assertThat(converter.convertToEntityAttribute(code)).isEqualTo(level);
    }

    @Test
    void verify_null_safe() {
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "b", "X", "BEGINNER"})
    void verify_unknown_code_is_rejected(String code) {
        assertThatThrownBy(() -> converter.convertToEntityAttribute(code)).isInstanceOf(IllegalArgumentException.class);
    }
}
