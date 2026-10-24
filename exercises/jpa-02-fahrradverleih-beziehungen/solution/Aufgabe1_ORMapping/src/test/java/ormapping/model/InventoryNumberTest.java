package ormapping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InventoryNumberTest {

    @Test
    void verify_valid_value_is_split_and_joined() {
        InventoryNumber number = InventoryNumber.of("CITY0001");

        assertThat(number.prefix()).isEqualTo("CITY");
        assertThat(number.number()).isEqualTo("0001");
        assertThat(number.value()).isEqualTo("CITY0001");
    }

    @ParameterizedTest
    @ValueSource(strings = {"CITY001", "CITY00001", "city0001", "CIT10001", "CITYA001"})
    void verify_invalid_values_are_rejected(String value) {
        assertThatThrownBy(() -> InventoryNumber.of(value)).isInstanceOf(IllegalArgumentException.class);
    }
}
