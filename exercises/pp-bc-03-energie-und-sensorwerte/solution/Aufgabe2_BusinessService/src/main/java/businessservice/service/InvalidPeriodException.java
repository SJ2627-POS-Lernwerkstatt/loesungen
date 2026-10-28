package businessservice.service;

public class InvalidPeriodException extends RuntimeException {

    public InvalidPeriodException(java.time.LocalDate from, java.time.LocalDate to) {
        super("end " + to + " must be after start " + from);
    }
}
