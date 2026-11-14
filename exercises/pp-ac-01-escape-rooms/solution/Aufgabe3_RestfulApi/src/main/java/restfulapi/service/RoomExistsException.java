package restfulapi.service;

public class RoomExistsException extends RuntimeException {

    public RoomExistsException(String venue, String name) {
        super("room " + name + " already exists in " + venue);
    }
}
