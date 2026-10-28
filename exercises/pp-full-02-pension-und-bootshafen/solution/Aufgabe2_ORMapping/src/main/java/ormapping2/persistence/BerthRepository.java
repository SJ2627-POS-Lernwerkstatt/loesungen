package ormapping2.persistence;

import ormapping2.model.Berth;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BerthRepository extends JpaRepository<Berth, Long> {
}
