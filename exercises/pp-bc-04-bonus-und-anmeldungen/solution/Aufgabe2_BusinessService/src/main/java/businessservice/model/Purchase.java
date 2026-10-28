package businessservice.model;

import java.time.LocalDate;
import java.util.Objects;

public record Purchase(String customerId, LocalDate date, ProductGroup group, long amountCents) {

    public Purchase {
        Objects.requireNonNull(customerId, "customerId");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(group, "group");
        if (amountCents <= 0) {
            throw new IllegalArgumentException("amountCents must be positive: " + amountCents);
        }
    }
}
