package businessservice.persistence;

import businessservice.model.Screening;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Stand-in until there is a database, so the Spring context can start. */
@Repository
public class InMemoryScreeningRepository implements ScreeningRepository {

    private final Map<Long, Screening> screenings = new ConcurrentHashMap<>();

    public void add(Screening screening) {
        screenings.put(screening.id(), screening);
    }

    @Override
    public Optional<Screening> findById(long id) {
        return Optional.ofNullable(screenings.get(id));
    }
}
