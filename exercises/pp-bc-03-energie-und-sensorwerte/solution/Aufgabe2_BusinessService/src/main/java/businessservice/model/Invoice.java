package businessservice.model;

import java.time.LocalDate;
import java.util.Objects;

public record Invoice(String meterId, LocalDate from, LocalDate to, long consumedKwh, long fedInKwh, long totalCents) {

    public Invoice {
        Objects.requireNonNull(meterId, "meterId");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
    }
}
