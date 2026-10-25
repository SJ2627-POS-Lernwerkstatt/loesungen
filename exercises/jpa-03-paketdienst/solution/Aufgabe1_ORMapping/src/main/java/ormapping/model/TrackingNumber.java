package ormapping.model;

import java.util.Objects;

/** International postal format: two letters, nine digits, two letters for the country, e.g. RR123456789AT. */
public record TrackingNumber(String value) {

    public TrackingNumber {
        Objects.requireNonNull(value, "value");
        if (!value.matches("[A-Z]{2}\\d{9}[A-Z]{2}")) {
            throw new IllegalArgumentException("invalid tracking number: " + value);
        }
    }

    public String countryCode() {
        return value.substring(11);
    }
}
