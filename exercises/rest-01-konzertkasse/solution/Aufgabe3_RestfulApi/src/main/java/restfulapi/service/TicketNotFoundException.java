package restfulapi.service;

public class TicketNotFoundException extends RuntimeException {

    public TicketNotFoundException(String ticketNumber) {
        super("no ticket " + ticketNumber);
    }
}
