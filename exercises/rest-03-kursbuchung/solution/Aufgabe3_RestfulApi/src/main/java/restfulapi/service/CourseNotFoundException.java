package restfulapi.service;

public class CourseNotFoundException extends RuntimeException {

    public CourseNotFoundException(String code) {
        super("no course " + code);
    }
}
