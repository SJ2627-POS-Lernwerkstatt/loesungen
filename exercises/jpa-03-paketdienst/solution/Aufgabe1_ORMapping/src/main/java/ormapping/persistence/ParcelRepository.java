package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ormapping.model.Parcel;

public interface ParcelRepository extends JpaRepository<Parcel, Long> {
}
