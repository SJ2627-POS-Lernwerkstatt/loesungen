package restfulapi.service;

public class SensorNotFoundException extends RuntimeException {

    public SensorNotFoundException(String sensorId) {
        super("no sensor " + sensorId);
    }
}
