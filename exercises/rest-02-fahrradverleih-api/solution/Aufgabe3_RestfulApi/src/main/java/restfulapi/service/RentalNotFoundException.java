package restfulapi.service;

public class RentalNotFoundException extends RuntimeException {

    public RentalNotFoundException(long id) {
        super("no rental " + id);
    }
}
