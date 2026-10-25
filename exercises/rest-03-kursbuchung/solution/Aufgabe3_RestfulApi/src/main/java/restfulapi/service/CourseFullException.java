package restfulapi.service;

public class CourseFullException extends RuntimeException {

    public CourseFullException(String code) {
        super("course " + code + " is full");
    }
}
