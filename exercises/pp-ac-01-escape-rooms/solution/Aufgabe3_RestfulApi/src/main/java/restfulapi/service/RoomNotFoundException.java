package restfulapi.service;

public class RoomNotFoundException extends RuntimeException {

    public RoomNotFoundException(long id) {
        super("room not found: " + id);
    }
}
