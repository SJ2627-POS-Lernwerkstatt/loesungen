package businessservice.service;

import businessservice.model.Order;
import businessservice.model.Parcel;
import businessservice.model.Zone;
import businessservice.persistence.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShippingServiceTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 2);

    @Mock
    private OrderRepository repository;

    private ShippingService service;

    @BeforeEach
    void createService() {
        service = new ShippingService(repository);
    }

    private static Order order(String number, Zone zone, long goodsValueCents, LocalDate date, Parcel... parcels) {
        return new Order(number, "Anna Gruber", zone, goodsValueCents, date, List.of(parcels));
    }

    @Test
    void verify_parcel_costs_in_parcel_order() {
        Order order = order("B-1", Zone.EU, 3000, MONDAY,
                new Parcel("P-2", 6_000, false),   // 1890
                new Parcel("P-1", 1_500, true));   // 990 + 1000

        assertThat(service.parcelCosts(order)).containsExactly(entry("P-2", 1890L), entry("P-1", 1990L));
        assertThat(service.shippingCents(order)).isEqualTo(1890 + 1990);
    }

    @Test
    void verify_summary_by_zone() {
        when(repository.findByDate(MONDAY)).thenReturn(List.of(
                order("B-1", Zone.DOMESTIC, 2000, MONDAY, new Parcel("P-1", 1_000, false)),             // 490
                order("B-2", Zone.DOMESTIC, 7000, MONDAY, new Parcel("P-2", 4_000, false),
                        new Parcel("P-3", 4_000, true)),                                                 // 0 + 1000
                order("B-3", Zone.WORLD, 1000, MONDAY, new Parcel("P-4", 12_000, false))));              // 5490

        assertThat(service.summaryByZone(MONDAY)).containsExactly(
                entry(Zone.DOMESTIC, new ZoneSummary(2, 3, 490 + 1000)),
                entry(Zone.EU, new ZoneSummary(0, 0, 0)),
                entry(Zone.WORLD, new ZoneSummary(1, 1, 5490)));
    }

    @Test
    void verify_summary_without_orders_has_all_zones() {
        when(repository.findByDate(MONDAY)).thenReturn(List.of());

        assertThat(service.summaryByZone(MONDAY))
                .containsOnlyKeys(Zone.DOMESTIC, Zone.EU, Zone.WORLD)
                .allSatisfy((zone, summary) -> assertThat(summary).isEqualTo(new ZoneSummary(0, 0, 0)));
    }

    @Test
    void verify_summary_ignores_orders_of_other_days() {
        when(repository.findByDate(MONDAY)).thenReturn(List.of(
                order("B-1", Zone.EU, 2000, MONDAY.minusDays(1), new Parcel("P-1", 1_000, false))));

        assertThat(service.summaryByZone(MONDAY).get(Zone.EU)).isEqualTo(new ZoneSummary(0, 0, 0));
    }

    @Test
    void verify_summary_with_too_heavy_parcel() {
        when(repository.findByDate(MONDAY)).thenReturn(List.of(
                order("B-1", Zone.EU, 2000, MONDAY, new Parcel("P-1", 40_000, false))));

        assertThatThrownBy(() -> service.summaryByZone(MONDAY)).isInstanceOf(ParcelTooHeavyException.class);
    }

    @Test
    void verify_invalid_data() {
        assertThatThrownBy(() -> new Parcel("P-1", 0, false)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> order("B-1", Zone.EU, 100, MONDAY)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> order("B-1", Zone.EU, -1, MONDAY, new Parcel("P-1", 10, false)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
