package businessservice.model;

import java.util.Objects;

public record Athlete(String name, String schoolClass) {

    public Athlete {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(schoolClass, "schoolClass");
    }
}
