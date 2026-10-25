package ormapping.grading;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ormapping.model.TrackingNumber;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class TrackingNumberGradingTest {

    @Test
    @DisplayName("TrackingNumber: gültige Werte")
    void valid_values() {
        for (String value : new String[]{"RR123456789AT", "CP000000001DE", "LX999999999CH"}) {
            assertThat(new TrackingNumber(value).value()).as("new TrackingNumber(\"%s\").value()", value).isEqualTo(value);
        }
    }

    @Test
    @DisplayName("TrackingNumber: ungültige Werte werden abgelehnt")
    void invalid_values() {
        for (String value : new String[]{"RR12345678AT", "RR1234567890AT", "rr123456789AT", "RR123456789at",
                "R1123456789AT", "RR12345678XAT", "RR123456789A1", ""}) {
            assertThat(catchThrowable(() -> new TrackingNumber(value)))
                    .as("new TrackingNumber(\"%s\")", value)
                    .isInstanceOf(IllegalArgumentException.class);
        }
        assertThat(catchThrowable(() -> new TrackingNumber(null))).as("new TrackingNumber(null)").isNotNull();
    }

    @Test
    @DisplayName("TrackingNumber: countryCode")
    void country_code() {
        assertThat(new TrackingNumber("RR123456789AT").countryCode()).isEqualTo("AT");
        assertThat(new TrackingNumber("CP000000001DE").countryCode()).isEqualTo("DE");
    }
}
