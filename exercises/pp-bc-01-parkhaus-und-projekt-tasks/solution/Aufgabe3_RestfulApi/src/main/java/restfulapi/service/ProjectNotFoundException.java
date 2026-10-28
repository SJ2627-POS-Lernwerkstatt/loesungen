package restfulapi.service;

public class ProjectNotFoundException extends RuntimeException {

    public ProjectNotFoundException(String key) {
        super("project not found: " + key);
    }
}
