package ormapping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TrackingNumberTest {

    @ParameterizedTest
    @ValueSource(strings = {"RR123456789AT", "CP000000001DE"})
    void verify_valid_values(String value) {
        assertThat(new TrackingNumber(value).value()).isEqualTo(value);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "RR12345678AT", "RR1234567890AT", "rr123456789AT", "RR123456789at", "R1123456789AT"})
    void verify_invalid_values_are_rejected(String value) {
        assertThatThrownBy(() -> new TrackingNumber(value)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void verify_country_code() {
        assertThat(new TrackingNumber("RR123456789AT").countryCode()).isEqualTo("AT");
    }
}
