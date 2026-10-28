package businessservice.model;

import java.util.Objects;

public record Meter(String id, String customer, Tariff tariff) {

    public Meter {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(customer, "customer");
        Objects.requireNonNull(tariff, "tariff");
    }
}
