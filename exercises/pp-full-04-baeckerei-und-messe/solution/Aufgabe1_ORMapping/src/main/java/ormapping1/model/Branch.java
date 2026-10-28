package ormapping1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;

@Entity
public class Branch extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 60)
    @Column(length = 60, nullable = false, unique = true)
    private String name;

    @NotNull
    @Valid
    @Embedded
    private Address address;

    @NotNull
    @Column(nullable = false)
    private LocalDate openedOn;

    protected Branch() {
    }

    public Branch(String name, Address address, LocalDate openedOn) {
        this.name = name;
        this.address = address;
        this.openedOn = openedOn;
    }

    public String getName() {
        return name;
    }

    public Address getAddress() {
        return address;
    }

    public LocalDate getOpenedOn() {
        return openedOn;
    }
}
