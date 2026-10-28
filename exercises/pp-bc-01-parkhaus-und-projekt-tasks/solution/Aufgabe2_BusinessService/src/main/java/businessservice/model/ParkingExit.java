package businessservice.model;

import java.time.LocalDateTime;
import java.util.Objects;

public record ParkingExit(String ticketNumber, LocalDateTime time) {

    public ParkingExit {
        Objects.requireNonNull(ticketNumber, "ticketNumber");
        Objects.requireNonNull(time, "time");
    }
}
