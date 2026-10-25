package restfulapi.service;

public class ParticipantNotFoundException extends RuntimeException {

    public ParticipantNotFoundException(String email) {
        super("no participant " + email);
    }
}
