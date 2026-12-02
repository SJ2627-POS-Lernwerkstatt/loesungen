package ormapping.events.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;

/** Base class: one table event, plus one table per subclass that shares its id. */
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Event extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false, unique = true)
    private String title;

    @NotNull
    @Column(nullable = false)
    private LocalDate heldOn;

    @NotNull
    @Valid
    @Embedded
    private Location location;

    protected Event() {
    }

    protected Event(String title, LocalDate heldOn, Location location) {
        this.title = title;
        this.heldOn = heldOn;
        this.location = location;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getHeldOn() {
        return heldOn;
    }

    public Location getLocation() {
        return location;
    }
}
