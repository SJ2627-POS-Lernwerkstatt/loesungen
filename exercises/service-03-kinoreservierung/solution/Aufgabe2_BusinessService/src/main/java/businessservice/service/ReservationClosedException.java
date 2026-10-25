package businessservice.service;

public class ReservationClosedException extends RuntimeException {

    public ReservationClosedException(long screeningId) {
        super("reservations for screening " + screeningId + " are closed");
    }
}
