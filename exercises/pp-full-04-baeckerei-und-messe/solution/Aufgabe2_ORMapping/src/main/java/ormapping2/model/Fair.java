package ormapping2.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Fair extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String name;

    @NotNull
    @Column(nullable = false)
    private LocalDate startsOn;

    @NotNull
    @Column(nullable = false)
    private LocalDate endsOn;

    @NotNull
    @Valid
    @Embedded
    private Address venue;

    @OneToMany(mappedBy = "fair", cascade = CascadeType.PERSIST)
    private List<Hall> halls = new ArrayList<>();

    protected Fair() {
    }

    public Fair(String name, LocalDate startsOn, LocalDate endsOn, Address venue) {
        this.name = name;
        this.startsOn = startsOn;
        this.endsOn = endsOn;
        this.venue = venue;
    }

    public void addHall(Hall hall) {
        hall.setFair(this);
        halls.add(hall);
    }

    public String getName() {
        return name;
    }

    public LocalDate getStartsOn() {
        return startsOn;
    }

    public LocalDate getEndsOn() {
        return endsOn;
    }

    public Address getVenue() {
        return venue;
    }

    public List<Hall> getHalls() {
        return Collections.unmodifiableList(halls);
    }
}
