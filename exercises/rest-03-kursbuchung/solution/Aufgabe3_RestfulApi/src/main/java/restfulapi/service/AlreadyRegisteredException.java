package restfulapi.service;

public class AlreadyRegisteredException extends RuntimeException {

    public AlreadyRegisteredException(String email) {
        super(email + " is already registered");
    }
}
