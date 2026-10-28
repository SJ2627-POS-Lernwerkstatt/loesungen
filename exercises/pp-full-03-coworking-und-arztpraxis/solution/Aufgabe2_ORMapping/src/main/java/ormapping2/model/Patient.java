package ormapping2.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

@Entity
public class Patient extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String name;

    @NotNull
    @Valid
    @Embedded
    private Address address;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "doctor_id", nullable = false, foreignKey = @ForeignKey(name = "fk_patient_doctor"))
    private Doctor doctor;

    protected Patient() {
    }

    public Patient(String name, Address address, Doctor doctor) {
        this.name = name;
        this.address = address;
        this.doctor = doctor;
    }

    public String getName() {
        return name;
    }

    public Address getAddress() {
        return address;
    }

    public Doctor getDoctor() {
        return doctor;
    }
}
