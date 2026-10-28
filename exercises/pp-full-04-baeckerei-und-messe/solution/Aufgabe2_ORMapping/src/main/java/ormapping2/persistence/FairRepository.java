package ormapping2.persistence;

import ormapping2.model.Fair;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FairRepository extends JpaRepository<Fair, Long> {
}
