package ormapping.courses.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

@Entity
public class Dancer extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 40)
    @Column(length = 40, nullable = false)
    private String firstName;

    @NotNull
    @Size(max = 40)
    @Column(length = 40, nullable = false)
    private String lastName;

    @NotNull
    @Email
    @Size(max = 120)
    @Column(length = 120, nullable = false, unique = true)
    private String email;

    protected Dancer() {
    }

    public Dancer(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }
}
