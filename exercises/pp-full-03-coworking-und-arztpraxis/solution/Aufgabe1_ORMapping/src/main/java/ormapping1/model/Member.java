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
public class Member extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String company;

    @NotNull
    @Column(length = 120, nullable = false, unique = true)
    private EmailAddress email;

    @NotNull
    @Valid
    @Embedded
    private Address address;

    @NotNull
    @Column(nullable = false)
    private LocalDate joinedOn;

    protected Member() {
    }

    public Member(String company, EmailAddress email, Address address, LocalDate joinedOn) {
        this.company = company;
        this.email = email;
        this.address = address;
        this.joinedOn = joinedOn;
    }

    public String getCompany() {
        return company;
    }

    public EmailAddress getEmail() {
        return email;
    }

    public Address getAddress() {
        return address;
    }

    public LocalDate getJoinedOn() {
        return joinedOn;
    }
}
