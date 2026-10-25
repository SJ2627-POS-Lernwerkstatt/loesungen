package businessservice.model;

import java.util.Objects;

public record Operator(String name) {

    public Operator {
        Objects.requireNonNull(name, "name");
    }
}
