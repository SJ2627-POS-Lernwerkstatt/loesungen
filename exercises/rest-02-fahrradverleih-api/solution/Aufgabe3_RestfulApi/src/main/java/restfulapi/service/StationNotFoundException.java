package restfulapi.service;

public class StationNotFoundException extends RuntimeException {

    public StationNotFoundException(long id) {
        super("no station " + id);
    }
}
