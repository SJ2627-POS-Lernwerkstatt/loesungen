package ormapping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ServiceLevelConverterTest {

    private final ServiceLevelConverter converter = new ServiceLevelConverter();

    @ParameterizedTest
    @EnumSource(ServiceLevel.class)
    void verify_round_trip(ServiceLevel level) {
        assertThat(converter.convertToEntityAttribute(converter.convertToDatabaseColumn(level))).isEqualTo(level);
    }

    @Test
    void verify_codes() {
        assertThat(converter.convertToDatabaseColumn(ServiceLevel.EXPRESS)).isEqualTo("X");
        assertThat(converter.convertToEntityAttribute("D")).isEqualTo(ServiceLevel.SAME_DAY);
    }

    @Test
    void verify_null_safe() {
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }

    @Test
    void verify_unknown_code_is_rejected() {
        assertThatThrownBy(() -> ServiceLevel.fromCode("Q")).isInstanceOf(IllegalArgumentException.class);
    }
}
