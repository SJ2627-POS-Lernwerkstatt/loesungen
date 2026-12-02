package ormapping.courses.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ormapping.courses.model.Dancer;

import java.util.Optional;

public interface DancerRepository extends JpaRepository<Dancer, Long> {

    Optional<Dancer> findByEmail(String email);
}
