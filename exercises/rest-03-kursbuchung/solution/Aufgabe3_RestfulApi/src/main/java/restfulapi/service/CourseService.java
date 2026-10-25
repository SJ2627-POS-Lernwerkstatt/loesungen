package restfulapi.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Stub: the controller tests replace it with a mock. */
@Service
public class CourseService {

    public List<CourseView> findAll(Category category) {
        return List.of();
    }

    public Optional<CourseView> findByCode(String code) {
        return Optional.empty();
    }

    public CourseView create(CourseCreateCmd course) {
        throw new UnsupportedOperationException("stub");
    }

    public CourseView update(String code, CourseUpdateCmd update) {
        throw new CourseNotFoundException(code);
    }

    public void delete(String code) {
        throw new CourseNotFoundException(code);
    }

    public List<ParticipantDto> participants(String code) {
        throw new CourseNotFoundException(code);
    }

    public ParticipantDto register(String code, ParticipantCmd participant) {
        throw new CourseNotFoundException(code);
    }

    public void unregister(String code, String email) {
        throw new CourseNotFoundException(code);
    }
}
