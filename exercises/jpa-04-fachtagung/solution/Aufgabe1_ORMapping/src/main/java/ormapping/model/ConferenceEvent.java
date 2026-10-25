package ormapping.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
public class ConferenceEvent extends AbstractPersistable<Long> {

    @NotNull
    @Column(length = 1, nullable = false)
    private EventFormat format;

    @NotNull
    @Size(max = 100)
    @Column(length = 100, nullable = false)
    private String title;

    @Size(max = 1000)
    @Column(length = 1000)
    private String description;

    @NotNull
    @Valid
    @Embedded
    private Room room;

    @ManyToMany
    @JoinTable(name = "event_speakers",
            joinColumns = @JoinColumn(name = "event_id", foreignKey = @ForeignKey(name = "fk_event_speakers_event")),
            inverseJoinColumns = @JoinColumn(name = "speaker_id", foreignKey = @ForeignKey(name = "fk_event_speakers_speaker")))
    private Set<Speaker> speakers = new HashSet<>();

    // Composition: a time slot only exists inside its event.
    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TimeSlot> timeSlots = new ArrayList<>();

    protected ConferenceEvent() {
    }

    public ConferenceEvent(EventFormat format, String title, String description, Room room) {
        this.format = format;
        this.title = title;
        this.description = description;
        this.room = room;
    }

    public EventFormat getFormat() {
        return format;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Room getRoom() {
        return room;
    }

    public Set<Speaker> getSpeakers() {
        return Collections.unmodifiableSet(speakers);
    }

    public void addSpeaker(Speaker speaker) {
        speakers.add(speaker);
    }

    public void removeSpeaker(Speaker speaker) {
        speakers.remove(speaker);
    }

    public List<TimeSlot> getTimeSlots() {
        return Collections.unmodifiableList(timeSlots);
    }

    public void addTimeSlot(TimeSlot timeSlot) {
        timeSlots.add(timeSlot);
        timeSlot.setEvent(this);
    }

    public void removeTimeSlot(TimeSlot timeSlot) {
        timeSlots.remove(timeSlot);
        timeSlot.setEvent(null);
    }
}
