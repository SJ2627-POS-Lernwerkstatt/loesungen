package ormapping.model;

import java.util.Objects;

/** Four upper-case letters and four digits, e.g. CITY0001. */
public record InventoryNumber(String prefix, String number) {

    public InventoryNumber {
        Objects.requireNonNull(prefix, "prefix");
        Objects.requireNonNull(number, "number");
        if (!prefix.matches("[A-Z]{4}")) {
            throw new IllegalArgumentException("prefix must be four upper-case letters: " + prefix);
        }
        if (!number.matches("\\d{4}")) {
            throw new IllegalArgumentException("number must be four digits: " + number);
        }
    }

    public String value() {
        return prefix + number;
    }

    public static InventoryNumber of(String value) {
        Objects.requireNonNull(value, "value");
        if (value.length() != 8) {
            throw new IllegalArgumentException("inventory number must have 8 characters: " + value);
        }
        return new InventoryNumber(value.substring(0, 4), value.substring(4));
    }
}
