package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ormapping.model.Animal;

public interface AnimalRepository extends JpaRepository<Animal, Long> {
}
