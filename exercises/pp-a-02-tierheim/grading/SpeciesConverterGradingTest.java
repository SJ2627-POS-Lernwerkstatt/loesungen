package ormapping.grading;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ormapping.model.Species;
import ormapping.model.SpeciesConverter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

class SpeciesConverterGradingTest {

    @Test
    @DisplayName("Species: Codes und fromCode")
    void species_codes() {
        assertThat(Species.KATZE.getCode()).isEqualTo("K");
        assertThat(Species.HUND.getCode()).isEqualTo("H");
        assertThat(Species.MEERSCHWEINCHEN.getCode()).isEqualTo("M");
        assertThat(Species.fromCode("H")).isEqualTo(Species.HUND);
        assertThatThrownBy(() -> Species.fromCode("Q")).as("fromCode(\"Q\")")
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("SpeciesConverter: null-sicher")
    void converter_null_safe() {
        SpeciesConverter converter = new SpeciesConverter();

        assertThat(catchThrowable(() -> converter.convertToDatabaseColumn(null))).as("convertToDatabaseColumn(null)").isNull();
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(catchThrowable(() -> converter.convertToEntityAttribute(null))).as("convertToEntityAttribute(null)").isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }
}
