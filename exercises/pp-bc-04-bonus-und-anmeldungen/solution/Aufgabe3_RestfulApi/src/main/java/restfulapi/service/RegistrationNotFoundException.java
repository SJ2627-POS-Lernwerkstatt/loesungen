package restfulapi.service;

public class RegistrationNotFoundException extends RuntimeException {

    public RegistrationNotFoundException(long id) {
        super("no registration " + id);
    }
}
