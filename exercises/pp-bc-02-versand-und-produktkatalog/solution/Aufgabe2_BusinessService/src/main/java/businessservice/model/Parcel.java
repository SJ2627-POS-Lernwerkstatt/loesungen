package businessservice.model;

import java.util.Objects;

public record Parcel(String trackingId, int weightGrams, boolean bulky) {

    public Parcel {
        Objects.requireNonNull(trackingId, "trackingId");
        if (weightGrams <= 0) {
            throw new IllegalArgumentException("weightGrams must be positive: " + weightGrams);
        }
    }
}
