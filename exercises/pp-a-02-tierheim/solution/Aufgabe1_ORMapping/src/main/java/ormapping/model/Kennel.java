package ormapping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

@Entity
public class Kennel extends AbstractPersistable<Long> {

    @NotNull
    @Column(nullable = false, unique = true)
    private Integer number;

    @NotNull
    @Size(max = 120)
    @Column(length = 120, nullable = false)
    private String description;

    protected Kennel() {
    }

    public Kennel(Integer number, String description) {
        this.number = number;
        this.description = description;
    }

    public Integer getNumber() {
        return number;
    }

    public String getDescription() {
        return description;
    }
}
