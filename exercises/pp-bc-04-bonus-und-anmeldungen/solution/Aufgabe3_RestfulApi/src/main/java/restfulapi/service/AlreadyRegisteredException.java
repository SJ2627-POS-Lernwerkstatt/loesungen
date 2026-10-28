package restfulapi.service;

public class AlreadyRegisteredException extends RuntimeException {

    public AlreadyRegisteredException(String campId, String child) {
        super(child + " is already registered for camp " + campId);
    }
}
