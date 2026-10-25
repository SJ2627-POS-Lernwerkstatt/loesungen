package businessservice.service;

public class NotEnoughSeatsException extends RuntimeException {

    public NotEnoughSeatsException(int requested, int free) {
        super("requested " + requested + " seats, only " + free + " free");
    }
}
