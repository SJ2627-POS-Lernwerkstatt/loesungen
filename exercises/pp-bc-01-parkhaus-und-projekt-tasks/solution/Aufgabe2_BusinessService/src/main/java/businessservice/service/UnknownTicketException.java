package businessservice.service;

public class UnknownTicketException extends RuntimeException {

    public UnknownTicketException(String ticketNumber) {
        super("unknown ticket: " + ticketNumber);
    }
}
