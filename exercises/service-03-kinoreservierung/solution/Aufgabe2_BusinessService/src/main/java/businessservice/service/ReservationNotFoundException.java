package businessservice.service;

public class ReservationNotFoundException extends RuntimeException {

    public ReservationNotFoundException(long id) {
        super("no reservation with id " + id);
    }
}
