package ormapping.events.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Entity
@PrimaryKeyJoinColumn(foreignKey = @ForeignKey(name = "fk_workshop_event"))
public class Workshop extends Event {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String trainer;

    @NotNull
    @Min(2)
    @Max(30)
    @Column(nullable = false)
    private Integer maxParticipants;

    protected Workshop() {
    }

    public Workshop(String title, LocalDate heldOn, Location location, String trainer, Integer maxParticipants) {
        super(title, heldOn, location);
        this.trainer = trainer;
        this.maxParticipants = maxParticipants;
    }

    public String getTrainer() {
        return trainer;
    }

    public Integer getMaxParticipants() {
        return maxParticipants;
    }
}
