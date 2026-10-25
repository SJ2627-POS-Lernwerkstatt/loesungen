package restfulapi.service;

import java.util.UUID;

public class ConcertNotFoundException extends RuntimeException {

    public ConcertNotFoundException(UUID reference) {
        super("no concert " + reference);
    }
}
