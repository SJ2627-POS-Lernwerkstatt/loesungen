package businessservice.model;

import java.time.LocalDateTime;
import java.util.Objects;

/** id is null until the repository saved the reservation. */
public record Reservation(Long id, long screeningId, String customer, int seats, LocalDateTime createdAt) {

    public Reservation {
        Objects.requireNonNull(customer, "customer");
        Objects.requireNonNull(createdAt, "createdAt");
    }

    public Reservation withId(long newId) {
        return new Reservation(newId, screeningId, customer, seats, createdAt);
    }
}
