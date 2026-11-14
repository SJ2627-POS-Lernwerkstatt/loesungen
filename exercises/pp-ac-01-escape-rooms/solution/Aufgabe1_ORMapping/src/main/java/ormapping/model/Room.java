package ormapping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

/** A room name is unique within its venue, not across all venues. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_room_venue_name", columnNames = {"venue_id", "name"}))
public class Room extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 60)
    @Column(length = 60, nullable = false)
    private String name;

    @NotNull
    @Size(max = 40)
    @Column(length = 40, nullable = false)
    private String theme;

    @NotNull
    @Min(1)
    @Column(nullable = false)
    private Integer minPlayers;

    @NotNull
    @Max(10)
    @Column(nullable = false)
    private Integer maxPlayers;

    @NotNull
    @Min(30)
    @Max(120)
    @Column(nullable = false)
    private Integer timeLimitMinutes;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "venue_id", nullable = false, foreignKey = @ForeignKey(name = "fk_room_venue"))
    private Venue venue;

    protected Room() {
    }

    public Room(String name, String theme, Integer minPlayers, Integer maxPlayers, Integer timeLimitMinutes) {
        this.name = name;
        this.theme = theme;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.timeLimitMinutes = timeLimitMinutes;
    }

    /** Only for Venue.addRoom / removeRoom, which keep both sides in sync. */
    void setVenue(Venue venue) {
        this.venue = venue;
    }

    public String getName() {
        return name;
    }

    public String getTheme() {
        return theme;
    }

    public Integer getMinPlayers() {
        return minPlayers;
    }

    public Integer getMaxPlayers() {
        return maxPlayers;
    }

    public Integer getTimeLimitMinutes() {
        return timeLimitMinutes;
    }

    public Venue getVenue() {
        return venue;
    }
}
