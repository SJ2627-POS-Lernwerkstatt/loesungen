package restfulapi.service;

public class MeasurementNotFoundException extends RuntimeException {

    public MeasurementNotFoundException(String sensorId, long id) {
        super("no measurement " + id + " for sensor " + sensorId);
    }
}
