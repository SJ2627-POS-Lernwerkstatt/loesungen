package restfulapi.service;

public class ProjectHasOpenTasksException extends RuntimeException {

    public ProjectHasOpenTasksException(String key, int openTasks) {
        super("project " + key + " still has " + openTasks + " open tasks");
    }
}
