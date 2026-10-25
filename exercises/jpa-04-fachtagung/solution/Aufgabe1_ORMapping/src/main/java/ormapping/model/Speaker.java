package ormapping.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;

@Entity
public class Speaker extends PersonRole {

    // SINGLE_TABLE: no nullable = false, attendees share the column.
    @NotNull
    @Column(length = 4, unique = true)
    private SpeakerCode speakerCode;

    protected Speaker() {
    }

    public Speaker(Person person, SpeakerCode speakerCode) {
        super(person);
        this.speakerCode = speakerCode;
    }

    public SpeakerCode getSpeakerCode() {
        return speakerCode;
    }
}
