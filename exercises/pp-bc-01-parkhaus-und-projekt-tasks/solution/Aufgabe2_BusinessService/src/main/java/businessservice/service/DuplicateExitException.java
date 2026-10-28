package businessservice.service;

public class DuplicateExitException extends RuntimeException {

    public DuplicateExitException(String ticketNumber) {
        super("ticket exits twice: " + ticketNumber);
    }
}
