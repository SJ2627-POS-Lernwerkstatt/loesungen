package restfulapi.service;

public class ProjectExistsException extends RuntimeException {

    public ProjectExistsException(String key) {
        super("project already exists: " + key);
    }
}
