package ormapping2.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Boat extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 60)
    @Column(length = 60, nullable = false)
    private String name;

    @NotNull
    @Column(length = 12, nullable = false, unique = true)
    private RegistrationNumber registrationNumber;

    @NotNull
    @Column(precision = 4, scale = 2, nullable = false)
    private BigDecimal lengthMeters;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false, foreignKey = @ForeignKey(name = "fk_boat_owner"))
    private Owner owner;

    /** At most one boat per berth: the foreign key column is unique. No berth yet: null. */
    @OneToOne
    @JoinColumn(name = "berth_id", unique = true, foreignKey = @ForeignKey(name = "fk_boat_berth"))
    private Berth berth;

    @ElementCollection
    @CollectionTable(name = "boat_maintenances",
            joinColumns = @JoinColumn(name = "boat_id", foreignKey = @ForeignKey(name = "fk_boat_maintenances_boat")))
    private List<@Valid Maintenance> maintenances = new ArrayList<>();

    protected Boat() {
    }

    public Boat(String name, RegistrationNumber registrationNumber, BigDecimal lengthMeters) {
        this.name = name;
        this.registrationNumber = registrationNumber;
        this.lengthMeters = lengthMeters;
    }

    /** Only via {@link Owner#addBoat}, which keeps both sides in sync. */
    void setOwner(Owner owner) {
        this.owner = owner;
    }

    /** The boat must fit: its length at most the berth's maximum length. */
    public void assignBerth(Berth berth) {
        if (berth != null && lengthMeters.compareTo(berth.getMaxLengthMeters()) > 0) {
            throw new IllegalArgumentException("boat " + name + " (" + lengthMeters + " m) is too long for berth "
                    + berth.getLabel() + " (" + berth.getMaxLengthMeters() + " m)");
        }
        this.berth = berth;
    }

    public void addMaintenance(Maintenance maintenance) {
        maintenances.add(maintenance);
    }

    public String getName() {
        return name;
    }

    public RegistrationNumber getRegistrationNumber() {
        return registrationNumber;
    }

    public BigDecimal getLengthMeters() {
        return lengthMeters;
    }

    public Owner getOwner() {
        return owner;
    }

    public Berth getBerth() {
        return berth;
    }

    public List<Maintenance> getMaintenances() {
        return Collections.unmodifiableList(maintenances);
    }
}
