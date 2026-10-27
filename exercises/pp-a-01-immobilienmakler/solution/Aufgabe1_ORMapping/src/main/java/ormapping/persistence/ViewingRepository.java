package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ormapping.model.Viewing;

public interface ViewingRepository extends JpaRepository<Viewing, Long> {
}
