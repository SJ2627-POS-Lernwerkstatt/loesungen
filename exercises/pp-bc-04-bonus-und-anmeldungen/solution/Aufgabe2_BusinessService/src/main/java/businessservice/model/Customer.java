package businessservice.model;

import java.util.Objects;

public record Customer(String id, String name, Tier tier) {

    public Customer {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(tier, "tier");
    }
}
