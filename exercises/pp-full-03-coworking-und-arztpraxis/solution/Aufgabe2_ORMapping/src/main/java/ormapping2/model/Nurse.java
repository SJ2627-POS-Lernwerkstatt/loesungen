package ormapping2.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("NURSE")
public class Nurse extends Employee {

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Shift shift;

    protected Nurse() {
    }

    public Nurse(String name, LocalDate birthDate, Address address, Shift shift) {
        super(name, birthDate, address);
        this.shift = shift;
    }

    public Shift getShift() {
        return shift;
    }
}
