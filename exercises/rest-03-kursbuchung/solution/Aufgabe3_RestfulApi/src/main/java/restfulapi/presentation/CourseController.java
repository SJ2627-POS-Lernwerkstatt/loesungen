package restfulapi.presentation;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import restfulapi.service.Category;
import restfulapi.service.CourseCreateCmd;
import restfulapi.service.CourseService;
import restfulapi.service.CourseUpdateCmd;
import restfulapi.service.CourseView;
import restfulapi.service.ParticipantCmd;
import restfulapi.service.ParticipantDto;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public List<CourseView> findAll(@RequestParam(required = false) Category category) {
        return courseService.findAll(category);
    }

    @GetMapping("/{code}")
    public ResponseEntity<CourseView> findByCode(@PathVariable String code) {
        return courseService.findByCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<CourseView> create(@Valid @RequestBody CourseCreateCmd course) {
        CourseView created = courseService.create(course);
        return ResponseEntity
                .created(linkTo(methodOn(CourseController.class).findByCode(created.code())).toUri())
                .body(created);
    }

    @PatchMapping("/{code}")
    public CourseView update(@PathVariable String code, @Valid @RequestBody CourseUpdateCmd update) {
        return courseService.update(code, update);
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> delete(@PathVariable String code) {
        courseService.delete(code);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{code}/participants")
    public ResponseEntity<List<ParticipantDto>> participants(@PathVariable String code) {
        return ResponseEntity.ok(courseService.participants(code));
    }

    @PostMapping("/{code}/participants")
    public ResponseEntity<ParticipantDto> register(@PathVariable String code, @Valid @RequestBody ParticipantCmd participant) {
        ParticipantDto registered = courseService.register(code, participant);
        return ResponseEntity
                .created(linkTo(methodOn(CourseController.class).participants(code)).slash(registered.email()).toUri())
                .body(registered);
    }

    @DeleteMapping("/{code}/participants/{email}")
    public ResponseEntity<Void> unregister(@PathVariable String code, @PathVariable String email) {
        courseService.unregister(code, email);
        return ResponseEntity.noContent().build();
    }
}
