package ormapping.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Animal extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 60)
    @Column(length = 60, nullable = false)
    private String name;

    @NotNull
    @Column(nullable = false)
    private LocalDate arrivalDate;

    @NotNull
    @Column(length = 1, nullable = false)
    private Species species;

    @OneToOne
    @JoinColumn(name = "kennel_id", foreignKey = @ForeignKey(name = "fk_animal_kennel"))
    private Kennel kennel;

    @ElementCollection
    @CollectionTable(name = "animal_vaccinations",
            joinColumns = @JoinColumn(name = "animal_id",
                    foreignKey = @ForeignKey(name = "fk_vaccinations_animal")))
    private List<Vaccination> vaccinations = new ArrayList<>();

    protected Animal() {
    }

    public Animal(String name, LocalDate arrivalDate, Species species) {
        this.name = name;
        this.arrivalDate = arrivalDate;
        this.species = species;
    }

    public void assignKennel(Kennel kennel) {
        this.kennel = kennel;
    }

    public void addVaccination(Vaccination vaccination) {
        vaccinations.add(vaccination);
    }

    public String getName() {
        return name;
    }

    public LocalDate getArrivalDate() {
        return arrivalDate;
    }

    public Species getSpecies() {
        return species;
    }

    public Kennel getKennel() {
        return kennel;
    }

    public List<Vaccination> getVaccinations() {
        return Collections.unmodifiableList(vaccinations);
    }
}
