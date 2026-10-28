package ormapping2.persistence;

import ormapping2.model.Doctor;
import ormapping2.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    long countByDoctor(Doctor doctor);
}
