package businessservice.model;

import java.time.LocalDateTime;
import java.util.Objects;

public record Screening(long id, String movie, String hall, LocalDateTime start, int seats) {

    public Screening {
        Objects.requireNonNull(movie, "movie");
        Objects.requireNonNull(hall, "hall");
        Objects.requireNonNull(start, "start");
        if (seats <= 0) {
            throw new IllegalArgumentException("seats must be positive: " + seats);
        }
    }
}
