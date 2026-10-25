package businessservice.model;

import java.time.LocalDate;
import java.util.Objects;

public record Performance(Athlete athlete, Discipline discipline, int value, LocalDate date) {

    public Performance {
        Objects.requireNonNull(athlete, "athlete");
        Objects.requireNonNull(discipline, "discipline");
        Objects.requireNonNull(date, "date");
        if (value <= 0) {
            throw new IllegalArgumentException("value must be positive: " + value);
        }
    }
}
