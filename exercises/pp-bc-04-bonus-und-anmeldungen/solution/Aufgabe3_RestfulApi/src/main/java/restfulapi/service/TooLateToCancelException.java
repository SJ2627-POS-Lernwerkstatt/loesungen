package restfulapi.service;

public class TooLateToCancelException extends RuntimeException {

    public TooLateToCancelException(long id, java.time.LocalDate start) {
        super("registration " + id + " can no longer be cancelled, the camp starts on " + start);
    }
}
