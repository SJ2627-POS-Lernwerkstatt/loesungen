package businessservice.service;

public class UnknownStationException extends RuntimeException {

    public UnknownStationException(String stationId) {
        super("unknown station: " + stationId);
    }
}
