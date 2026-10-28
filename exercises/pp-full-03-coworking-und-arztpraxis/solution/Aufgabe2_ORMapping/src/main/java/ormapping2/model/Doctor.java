package ormapping2.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("DOCTOR")
public class Doctor extends Employee {

    // SINGLE_TABLE: the column must allow null (nurses and clerks have no specialty), so the rule is @NotNull only.
    @NotNull
    @Size(max = 60)
    @Column(length = 60)
    private String specialty;

    protected Doctor() {
    }

    public Doctor(String name, LocalDate birthDate, Address address, String specialty) {
        super(name, birthDate, address);
        this.specialty = specialty;
    }

    public String getSpecialty() {
        return specialty;
    }
}
