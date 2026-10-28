package businessservice.service;

import businessservice.model.Order;
import businessservice.model.Parcel;
import businessservice.model.Zone;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShippingRulesTest {

    private final ShippingRules rules = new ShippingRules();

    private static Order order(Zone zone, long goodsValueCents, Parcel parcel) {
        return new Order("B-1", "Anna Gruber", zone, goodsValueCents, LocalDate.of(2026, 11, 2), List.of(parcel));
    }

    @ParameterizedTest(name = "{0}, {1} g -> {2} cent")
    @CsvSource({
            "DOMESTIC, 1, 490",
            "DOMESTIC, 2000, 490",     // exactly on the step
            "DOMESTIC, 2001, 690",     // just above
            "EU, 5000, 1390",
            "EU, 5001, 1890",
            "WORLD, 10000, 3490",
            "WORLD, 10001, 5490",
            "WORLD, 31500, 5490"       // heaviest allowed parcel
    })
    void verify_postage_by_zone_and_weight(Zone zone, int grams, long expectedCents) {
        assertThat(rules.postageCents(zone, new Parcel("P-1", grams, false))).isEqualTo(expectedCents);
    }

    @Test
    void verify_too_heavy() {
        Parcel heavy = new Parcel("P-9", 31_501, false);

        assertThatThrownBy(() -> rules.postageCents(Zone.EU, heavy))
                .isInstanceOf(ParcelTooHeavyException.class)
                .hasMessageContaining("P-9");
    }

    @Test
    void verify_bulky_surcharge() {
        Parcel bulky = new Parcel("P-2", 3_000, true);

        assertThat(rules.parcelCents(order(Zone.EU, 2000, bulky), bulky)).isEqualTo(1390 + 1000);
    }

    @Test
    void verify_free_shipping_only_domestic_from_50_euros() {
        Parcel parcel = new Parcel("P-3", 1_000, false);

        assertThat(rules.parcelCents(order(Zone.DOMESTIC, 4999, parcel), parcel)).isEqualTo(490);
        assertThat(rules.parcelCents(order(Zone.DOMESTIC, 5000, parcel), parcel)).isZero();
        assertThat(rules.parcelCents(order(Zone.EU, 9000, parcel), parcel)).isEqualTo(990);
    }

    @Test
    void verify_bulky_surcharge_stays_with_free_shipping() {
        Parcel bulky = new Parcel("P-4", 1_000, true);

        assertThat(rules.parcelCents(order(Zone.DOMESTIC, 8000, bulky), bulky)).isEqualTo(1000);
    }
}
