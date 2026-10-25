package businessservice.model;

import java.time.LocalDateTime;
import java.util.Objects;

public record ChargingSession(String stationId, String vehicle, LocalDateTime start, LocalDateTime end, int energyWh) {

    public ChargingSession {
        Objects.requireNonNull(stationId, "stationId");
        Objects.requireNonNull(vehicle, "vehicle");
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("end before start");
        }
        if (energyWh < 0) {
            throw new IllegalArgumentException("energyWh must not be negative: " + energyWh);
        }
    }
}
