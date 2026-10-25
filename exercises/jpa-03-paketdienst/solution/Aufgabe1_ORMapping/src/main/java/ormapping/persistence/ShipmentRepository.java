package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ormapping.model.Shipment;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
}
