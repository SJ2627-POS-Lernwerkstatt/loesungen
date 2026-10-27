package ormapping.model;

/** Rich type: a validated e-mail address, stored as its string value. */
public record EmailAddress(String value) {

    public EmailAddress {
        if (value == null || !value.matches("[^@\\s]+@[^@\\s.]+\\.[A-Za-z]{2,}")) {
            throw new IllegalArgumentException("not an e-mail address: " + value);
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
