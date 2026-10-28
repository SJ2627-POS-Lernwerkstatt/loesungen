package restfulapi.service;

public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(String key, String number) {
        super("task " + number + " not found in project " + key);
    }
}
