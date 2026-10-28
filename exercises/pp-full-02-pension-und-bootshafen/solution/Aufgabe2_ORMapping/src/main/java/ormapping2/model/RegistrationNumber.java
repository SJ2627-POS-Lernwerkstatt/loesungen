package ormapping2.model;

/** Rich type: a boat registration like {@code AT-123456} – country code, hyphen, 4 to 6 digits. */
public record RegistrationNumber(String value) {

    public RegistrationNumber {
        if (value == null || !value.matches("[A-Z]{2}-\\d{4,6}")) {
            throw new IllegalArgumentException("not a registration number: " + value);
        }
    }
}
