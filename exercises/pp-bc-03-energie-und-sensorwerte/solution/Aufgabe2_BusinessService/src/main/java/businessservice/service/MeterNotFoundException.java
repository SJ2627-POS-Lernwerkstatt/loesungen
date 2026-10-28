package businessservice.service;

public class MeterNotFoundException extends RuntimeException {

    public MeterNotFoundException(String meterId) {
        super("no meter " + meterId);
    }
}
