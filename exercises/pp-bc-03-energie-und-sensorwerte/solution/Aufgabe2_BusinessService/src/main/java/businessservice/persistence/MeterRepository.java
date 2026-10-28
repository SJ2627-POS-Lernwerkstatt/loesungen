package businessservice.persistence;

import businessservice.model.Meter;

import java.util.Optional;

public interface MeterRepository {

    Optional<Meter> findById(String id);
}
