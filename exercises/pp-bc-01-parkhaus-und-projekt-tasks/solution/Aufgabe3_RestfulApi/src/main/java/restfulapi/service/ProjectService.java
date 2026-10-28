package restfulapi.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Stub: the controller tests replace it with a mock. */
@Service
public class ProjectService {

    public List<ProjectView> findAll() {
        return List.of();
    }

    public Optional<ProjectView> findByKey(String key) {
        return Optional.empty();
    }

    public ProjectView create(ProjectCreateCmd project) {
        throw new UnsupportedOperationException("stub");
    }

    public void delete(String key) {
        throw new ProjectNotFoundException(key);
    }

    /** {@code status} is optional: {@code null} returns all tasks. */
    public List<TaskView> tasks(String key, TaskStatus status) {
        throw new ProjectNotFoundException(key);
    }

    public TaskView task(String key, String number) {
        throw new ProjectNotFoundException(key);
    }

    public TaskView addTask(String key, TaskCreateCmd task) {
        throw new ProjectNotFoundException(key);
    }

    public TaskView changeStatus(String key, String number, TaskStatusCmd change) {
        throw new ProjectNotFoundException(key);
    }
}
