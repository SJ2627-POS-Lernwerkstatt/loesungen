package ormapping1.model;

/** Rich type: an Austrian licence plate like {@code W-12345A}: district, hyphen, 3 to 6 letters or digits. */
public record LicensePlate(String value) {

    public LicensePlate {
        if (value == null || !value.matches("[A-Z]{1,2}-[0-9A-Z]{3,6}")) {
            throw new IllegalArgumentException("not a licence plate: " + value);
        }
    }
}
