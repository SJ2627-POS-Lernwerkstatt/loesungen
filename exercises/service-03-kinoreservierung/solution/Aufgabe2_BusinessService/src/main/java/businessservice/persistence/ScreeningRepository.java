package businessservice.persistence;

import businessservice.model.Screening;

import java.util.Optional;

public interface ScreeningRepository {

    Optional<Screening> findById(long id);
}
