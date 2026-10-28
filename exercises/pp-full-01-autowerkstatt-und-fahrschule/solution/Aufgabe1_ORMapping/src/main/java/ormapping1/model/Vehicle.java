package ormapping1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_vehicle_license_plate", columnNames = "license_plate"))
public class Vehicle extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 40)
    @Column(length = 40, nullable = false)
    private String brand;

    @NotNull
    @Column(name = "license_plate", length = 12, nullable = false)
    private LicensePlate licensePlate;

    /** Date of the next periodic inspection ("Pickerl"); unknown for new vehicles. */
    private LocalDate nextInspection;

    protected Vehicle() {
    }

    public Vehicle(String brand, LicensePlate licensePlate, LocalDate nextInspection) {
        this.brand = brand;
        this.licensePlate = licensePlate;
        this.nextInspection = nextInspection;
    }

    public String getBrand() {
        return brand;
    }

    public LicensePlate getLicensePlate() {
        return licensePlate;
    }

    public LocalDate getNextInspection() {
        return nextInspection;
    }
}
