package ormapping.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RichTypesTest {

    @ParameterizedTest
    @ValueSource(strings = {"FR", "FRM", "ABCD"})
    void verify_valid_speaker_codes(String value) {
        assertThat(new SpeakerCode(value).value()).isEqualTo(value);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "F", "ABCDE", "frm", "F1M"})
    void verify_invalid_speaker_codes_are_rejected(String value) {
        assertThatThrownBy(() -> new SpeakerCode(value)).isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"VIE000123", "GRZ999999"})
    void verify_valid_ticket_numbers(String value) {
        assertThat(new TicketNumber(value).value()).isEqualTo(value);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "VIE00012", "VIE0001234", "vie000123", "VI1000123", "VIE00012X"})
    void verify_invalid_ticket_numbers_are_rejected(String value) {
        assertThatThrownBy(() -> new TicketNumber(value)).isInstanceOf(IllegalArgumentException.class);
    }
}
