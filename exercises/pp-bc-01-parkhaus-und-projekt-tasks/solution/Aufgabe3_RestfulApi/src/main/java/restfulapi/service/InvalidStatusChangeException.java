package restfulapi.service;

public class InvalidStatusChangeException extends RuntimeException {

    public InvalidStatusChangeException(String number, TaskStatus from, TaskStatus to) {
        super("task " + number + ": " + from + " -> " + to + " is not allowed");
    }
}
