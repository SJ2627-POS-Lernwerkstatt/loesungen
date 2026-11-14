package ormapping.model;

/** Rich type: a booking code like {@code WIE-00042}: three capital letters, hyphen, five digits. */
public record BookingCode(String value) {

    public BookingCode {
        if (value == null || !value.matches("[A-Z]{3}-[0-9]{5}")) {
            throw new IllegalArgumentException("not a booking code: " + value);
        }
    }
}
