package restfulapi.service;

public class CampFullException extends RuntimeException {

    public CampFullException(String campId, int capacity) {
        super("camp " + campId + " is full (" + capacity + " places)");
    }
}
