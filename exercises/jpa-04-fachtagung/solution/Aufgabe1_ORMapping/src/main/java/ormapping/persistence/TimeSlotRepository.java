package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ormapping.model.TimeSlot;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {
}
