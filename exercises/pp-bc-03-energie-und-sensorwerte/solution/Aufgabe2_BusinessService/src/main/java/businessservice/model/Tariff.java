package businessservice.model;

import java.util.Objects;

/** Prices in cent: base fee per month, energy and feed-in per kWh. */
public record Tariff(String code, long baseFeePerMonthCents, long energyPerKwhCents, long feedInPerKwhCents) {

    public Tariff {
        Objects.requireNonNull(code, "code");
        if (baseFeePerMonthCents < 0 || energyPerKwhCents < 0 || feedInPerKwhCents < 0) {
            throw new IllegalArgumentException("prices must not be negative");
        }
    }
}
