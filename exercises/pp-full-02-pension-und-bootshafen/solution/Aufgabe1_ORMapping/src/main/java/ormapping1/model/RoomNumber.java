package ormapping1.model;

/** Rich type: a room number like {@code D-101} – building letter, hyphen, three digits. */
public record RoomNumber(String value) {

    public RoomNumber {
        if (value == null || !value.matches("[A-Z]-\\d{3}")) {
            throw new IllegalArgumentException("not a room number: " + value);
        }
    }
}
