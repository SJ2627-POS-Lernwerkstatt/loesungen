package restfulapi.service;

public class AgeNotAllowedException extends RuntimeException {

    public AgeNotAllowedException(String campId, int age, int minAge, int maxAge) {
        super("camp " + campId + " is for ages " + minAge + " to " + maxAge + ", child is " + age);
    }
}
