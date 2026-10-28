package ormapping2.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

@Entity
public class Instructor extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String name;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "school_id", nullable = false, foreignKey = @ForeignKey(name = "fk_instructor_school"))
    private DrivingSchool school;

    protected Instructor() {
    }

    public Instructor(String name, DrivingSchool school) {
        this.name = name;
        this.school = school;
    }

    public String getName() {
        return name;
    }

    public DrivingSchool getSchool() {
        return school;
    }
}
