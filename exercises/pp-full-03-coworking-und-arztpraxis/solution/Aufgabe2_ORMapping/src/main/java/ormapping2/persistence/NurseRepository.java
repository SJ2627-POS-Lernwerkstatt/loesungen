package ormapping2.persistence;

import ormapping2.model.Nurse;
import ormapping2.model.Shift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NurseRepository extends JpaRepository<Nurse, Long> {

    List<Nurse> findAllByShift(Shift shift);
}
