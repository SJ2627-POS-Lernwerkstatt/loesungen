package businessservice.model;

import java.time.LocalDateTime;
import java.util.Objects;

public record ParkingTicket(String number, String licensePlate, LocalDateTime entry) {

    public ParkingTicket {
        Objects.requireNonNull(number, "number");
        Objects.requireNonNull(licensePlate, "licensePlate");
        Objects.requireNonNull(entry, "entry");
        if (number.isBlank()) {
            throw new IllegalArgumentException("number must not be blank");
        }
    }
}
