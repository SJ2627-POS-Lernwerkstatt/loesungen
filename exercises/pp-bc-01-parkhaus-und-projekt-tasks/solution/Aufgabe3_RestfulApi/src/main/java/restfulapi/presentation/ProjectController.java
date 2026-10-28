package restfulapi.presentation;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import restfulapi.service.ProjectCreateCmd;
import restfulapi.service.ProjectService;
import restfulapi.service.ProjectView;
import restfulapi.service.TaskCreateCmd;
import restfulapi.service.TaskStatus;
import restfulapi.service.TaskStatusCmd;
import restfulapi.service.TaskView;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<ProjectView> findAll() {
        return projectService.findAll();
    }

    @GetMapping("/{key}")
    public ResponseEntity<ProjectView> findByKey(@PathVariable String key) {
        return projectService.findByKey(key)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ProjectView> create(@Valid @RequestBody ProjectCreateCmd project) {
        ProjectView created = projectService.create(project);
        return ResponseEntity
                .created(linkTo(methodOn(ProjectController.class).findByKey(created.key())).toUri())
                .body(created);
    }

    @DeleteMapping("/{key}")
    public ResponseEntity<Void> delete(@PathVariable String key) {
        projectService.delete(key);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{key}/tasks")
    public List<TaskView> tasks(@PathVariable String key, @RequestParam(required = false) TaskStatus status) {
        return projectService.tasks(key, status);
    }

    @GetMapping("/{key}/tasks/{number}")
    public ResponseEntity<TaskView> task(@PathVariable String key, @PathVariable String number) {
        return ResponseEntity.ok(projectService.task(key, number));
    }

    @PostMapping("/{key}/tasks")
    public ResponseEntity<TaskView> addTask(@PathVariable String key, @Valid @RequestBody TaskCreateCmd task) {
        TaskView created = projectService.addTask(key, task);
        return ResponseEntity
                .created(linkTo(methodOn(ProjectController.class).task(key, created.number())).toUri())
                .body(created);
    }

    @PatchMapping("/{key}/tasks/{number}")
    public TaskView changeStatus(@PathVariable String key, @PathVariable String number,
                                 @Valid @RequestBody TaskStatusCmd change) {
        return projectService.changeStatus(key, number, change);
    }
}
