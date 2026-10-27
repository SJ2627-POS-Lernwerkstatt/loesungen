package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ormapping.model.Kennel;

public interface KennelRepository extends JpaRepository<Kennel, Long> {
}
