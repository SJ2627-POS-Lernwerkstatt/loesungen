package ormapping2.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("CLERK")
public class Clerk extends Employee {

    @NotNull
    @Size(max = 40)
    @Column(length = 40)
    private String department;

    protected Clerk() {
    }

    public Clerk(String name, LocalDate birthDate, Address address, String department) {
        super(name, birthDate, address);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }
}
