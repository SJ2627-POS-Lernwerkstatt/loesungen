package businessservice.service;

public class MeterRunsBackwardsException extends RuntimeException {

    public MeterRunsBackwardsException(String meterId, String counter, long start, long end) {
        super("meter " + meterId + ": " + counter + " went from " + start + " to " + end);
    }
}
