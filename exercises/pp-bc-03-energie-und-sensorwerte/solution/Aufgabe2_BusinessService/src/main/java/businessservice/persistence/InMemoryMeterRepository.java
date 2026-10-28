package businessservice.persistence;

import businessservice.model.Meter;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Stand-in until there is a database, so the Spring context can start. */
@Repository
public class InMemoryMeterRepository implements MeterRepository {

    private final Map<String, Meter> meters = new ConcurrentHashMap<>();

    public void add(Meter meter) {
        meters.put(meter.id(), meter);
    }

    @Override
    public Optional<Meter> findById(String id) {
        return Optional.ofNullable(meters.get(id));
    }
}
