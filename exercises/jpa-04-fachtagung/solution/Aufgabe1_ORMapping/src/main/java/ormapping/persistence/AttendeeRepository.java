package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ormapping.model.Attendee;

public interface AttendeeRepository extends JpaRepository<Attendee, Long> {
}
