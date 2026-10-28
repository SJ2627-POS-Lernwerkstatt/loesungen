package ormapping1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

@Entity
public class Mechanic extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String name;

    @NotNull
    @Column(nullable = false)
    private Integer hiredYear;

    protected Mechanic() {
    }

    public Mechanic(String name, Integer hiredYear) {
        this.name = name;
        this.hiredYear = hiredYear;
    }

    public String getName() {
        return name;
    }

    public Integer getHiredYear() {
        return hiredYear;
    }
}
