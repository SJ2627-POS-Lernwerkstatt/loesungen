package restfulapi.service;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Stub: the controller tests replace it with a mock. */
@Service
public class SensorService {

    /** {@code from} and {@code to} may be null: then the last 24 hours. */
    public List<MeasurementView> measurements(String sensorId, LocalDateTime from, LocalDateTime to) {
        throw new SensorNotFoundException(sensorId);
    }

    /** The newest {@code count} measurements, newest first. */
    public List<MeasurementView> latest(String sensorId, int count) {
        throw new SensorNotFoundException(sensorId);
    }

    /** Empty if the sensor has no measurements that day. */
    public Optional<DailyStatisticsView> statistics(String sensorId, LocalDate date) {
        throw new SensorNotFoundException(sensorId);
    }

    public MeasurementView measurement(String sensorId, long id) {
        throw new SensorNotFoundException(sensorId);
    }

    public MeasurementView add(String sensorId, MeasurementCreateCmd measurement) {
        throw new SensorNotFoundException(sensorId);
    }
}
