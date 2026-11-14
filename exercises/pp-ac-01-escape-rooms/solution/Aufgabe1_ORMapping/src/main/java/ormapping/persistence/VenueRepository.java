package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ormapping.model.Venue;

public interface VenueRepository extends JpaRepository<Venue, Long> {
}
