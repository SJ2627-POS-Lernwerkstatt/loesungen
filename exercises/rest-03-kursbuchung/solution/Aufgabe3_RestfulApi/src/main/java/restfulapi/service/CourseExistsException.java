package restfulapi.service;

public class CourseExistsException extends RuntimeException {

    public CourseExistsException(String code) {
        super("course " + code + " already exists");
    }
}
