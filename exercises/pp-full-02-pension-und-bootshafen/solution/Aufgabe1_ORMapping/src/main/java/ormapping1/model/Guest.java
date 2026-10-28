package ormapping1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

@Entity
public class Guest extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String name;

    @NotNull
    @Column(length = 120, nullable = false, unique = true)
    private EmailAddress email;

    @NotNull
    @Valid
    @Embedded
    private Address address;

    protected Guest() {
    }

    public Guest(String name, EmailAddress email, Address address) {
        this.name = name;
        this.email = email;
        this.address = address;
    }

    public String getName() {
        return name;
    }

    public EmailAddress getEmail() {
        return email;
    }

    public Address getAddress() {
        return address;
    }
}
