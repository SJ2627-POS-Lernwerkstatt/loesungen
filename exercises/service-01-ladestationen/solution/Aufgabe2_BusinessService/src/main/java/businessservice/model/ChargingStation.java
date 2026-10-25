package businessservice.model;

import java.util.Objects;

public record ChargingStation(String id, Operator operator, int powerKw) {

    public ChargingStation {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(operator, "operator");
        if (powerKw <= 0) {
            throw new IllegalArgumentException("powerKw must be positive: " + powerKw);
        }
    }

    /** Stations up to 22 kW charge with alternating current. */
    public boolean isAc() {
        return powerKw <= 22;
    }
}
