package ormapping1.persistence;

import ormapping1.model.LicensePlate;
import ormapping1.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByLicensePlate(LicensePlate licensePlate);
}
