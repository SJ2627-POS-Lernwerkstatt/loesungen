package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ormapping.model.Speaker;

public interface SpeakerRepository extends JpaRepository<Speaker, Long> {
}
