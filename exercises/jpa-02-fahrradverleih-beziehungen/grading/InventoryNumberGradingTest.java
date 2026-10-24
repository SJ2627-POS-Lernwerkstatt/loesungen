package ormapping.grading;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ormapping.model.InventoryNumber;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class InventoryNumberGradingTest {

    @Test
    @DisplayName("InventoryNumber: gültige Werte")
    void valid_values() {
        InventoryNumber fromValue = InventoryNumber.of("CITY0001");

        assertThat(fromValue.prefix()).as("prefix von CITY0001").isEqualTo("CITY");
        assertThat(fromValue.number()).as("number von CITY0001").isEqualTo("0001");
        assertThat(fromValue.value()).as("value()").isEqualTo("CITY0001");
        assertThat(new InventoryNumber("LAST", "0815").value()).as("value() von LAST/0815").isEqualTo("LAST0815");
        assertThat(InventoryNumber.of("CITY0001")).as("equals").isEqualTo(new InventoryNumber("CITY", "0001"));
    }

    @Test
    @DisplayName("InventoryNumber: ungültige Werte werden abgelehnt")
    void invalid_values() {
        for (String value : List.of("CITY001", "CITY00001", "city0001", "CIT10001", "CITYA001")) {
            assertThat(catchThrowable(() -> InventoryNumber.of(value)))
                    .as("InventoryNumber.of(\"%s\") muss eine IllegalArgumentException werfen", value)
                    .isInstanceOf(IllegalArgumentException.class);
        }
        assertThat(catchThrowable(() -> new InventoryNumber("CIT", "0001")))
                .as("new InventoryNumber(\"CIT\", \"0001\") muss eine IllegalArgumentException werfen")
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(catchThrowable(() -> new InventoryNumber(null, "0001")))
                .as("new InventoryNumber(null, \"0001\") muss abgelehnt werden")
                .isNotNull();
    }
}
