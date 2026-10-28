package businessservice.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public record Order(String number, String customer, Zone zone, long goodsValueCents, LocalDate date, List<Parcel> parcels) {

    public Order {
        Objects.requireNonNull(number, "number");
        Objects.requireNonNull(customer, "customer");
        Objects.requireNonNull(zone, "zone");
        Objects.requireNonNull(date, "date");
        if (goodsValueCents < 0) {
            throw new IllegalArgumentException("goodsValueCents must not be negative: " + goodsValueCents);
        }
        parcels = List.copyOf(parcels);
        if (parcels.isEmpty()) {
            throw new IllegalArgumentException("order " + number + " has no parcels");
        }
    }
}
