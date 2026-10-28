package businessservice.service;

import businessservice.model.ProductGroup;
import businessservice.model.Purchase;
import businessservice.model.Tier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BonusCalculatorTest {

    private final BonusCalculator calculator = new BonusCalculator();

    private static Purchase purchase(ProductGroup group, long cents) {
        return new Purchase("K-1", LocalDate.of(2026, 11, 2), group, cents);
    }

    @ParameterizedTest(name = "{0} {1} cent as {2} -> {3}")
    @CsvSource({
            "FOOD, 4999, BASIC, 49",        // only full euros count
            "FOOD, 5000, BASIC, 50",
            "ELECTRONICS, 5000, BASIC, 100",
            "FASHION, 5000, BASIC, 150",
            "FOOD, 5000, SILVER, 75",
            "FOOD, 5100, SILVER, 76",       // 51 * 1.5 = 76.5, rounded down
            "FASHION, 5000, GOLD, 300",
            "FOOD, 99, GOLD, 0"             // less than one euro
    })
    void verify_points(ProductGroup group, long cents, Tier tier, long expected) {
        assertThat(calculator.points(purchase(group, cents), tier)).isEqualTo(expected);
    }

    @Test
    void verify_invalid_purchase() {
        assertThatThrownBy(() -> purchase(ProductGroup.FOOD, 0)).isInstanceOf(IllegalArgumentException.class);
    }
}
