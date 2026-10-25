package restfulapi.service;

import java.util.UUID;

public class ConcertHasTicketsException extends RuntimeException {

    public ConcertHasTicketsException(UUID reference) {
        super("concert " + reference + " has sold tickets");
    }
}
