package restfulapi.service;

public class CapacityTooSmallException extends RuntimeException {

    public CapacityTooSmallException(int requested, int participants) {
        super("max-participants " + requested + " is below the " + participants + " registered participants");
    }
}
