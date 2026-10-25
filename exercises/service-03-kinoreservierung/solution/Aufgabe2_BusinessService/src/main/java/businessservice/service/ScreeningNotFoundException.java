package businessservice.service;

public class ScreeningNotFoundException extends RuntimeException {

    public ScreeningNotFoundException(long id) {
        super("no screening with id " + id);
    }
}
