package ormapping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class EventFormatConverterTest {

    private final EventFormatConverter converter = new EventFormatConverter();

    @ParameterizedTest
    @EnumSource(EventFormat.class)
    void verify_round_trip(EventFormat format) {
        assertThat(converter.convertToEntityAttribute(converter.convertToDatabaseColumn(format))).isEqualTo(format);
    }

    @Test
    void verify_null_safe() {
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }
}
