package ormapping.model;

import java.util.Objects;

/** Three upper-case letters and six digits, e.g. VIE000123. */
public record TicketNumber(String value) {

    public TicketNumber {
        Objects.requireNonNull(value, "value");
        if (!value.matches("[A-Z]{3}\\d{6}")) {
            throw new IllegalArgumentException("invalid ticket number: " + value);
        }
    }
}
