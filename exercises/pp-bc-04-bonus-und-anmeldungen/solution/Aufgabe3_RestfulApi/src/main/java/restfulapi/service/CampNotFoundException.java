package restfulapi.service;

public class CampNotFoundException extends RuntimeException {

    public CampNotFoundException(String campId) {
        super("no camp " + campId);
    }
}
