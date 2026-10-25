package ormapping.model;

import java.util.Objects;

/** Two to four upper-case letters, e.g. FRM. */
public record SpeakerCode(String value) {

    public SpeakerCode {
        Objects.requireNonNull(value, "value");
        if (!value.matches("[A-Z]{2,4}")) {
            throw new IllegalArgumentException("invalid speaker code: " + value);
        }
    }
}
