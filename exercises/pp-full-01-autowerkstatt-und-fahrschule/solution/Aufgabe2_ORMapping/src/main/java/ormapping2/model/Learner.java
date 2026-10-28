package ormapping2.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Learner extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String name;

    @NotNull
    @Column(nullable = false)
    private LocalDate birthDate;

    @NotNull
    @Column(length = 2, nullable = false)
    private LicenseClass licenseClass;

    /** Not yet assigned: null. */
    @ManyToOne
    @JoinColumn(name = "instructor_id", foreignKey = @ForeignKey(name = "fk_learner_instructor"))
    private Instructor instructor;

    @OneToMany(mappedBy = "learner", cascade = CascadeType.PERSIST)
    private List<DrivingLesson> lessons = new ArrayList<>();

    protected Learner() {
    }

    public Learner(String name, LocalDate birthDate, LicenseClass licenseClass) {
        this.name = name;
        this.birthDate = birthDate;
        this.licenseClass = licenseClass;
    }

    public void assignInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    public void addLesson(DrivingLesson lesson) {
        lesson.setLearner(this);
        lessons.add(lesson);
    }

    public void removeLesson(DrivingLesson lesson) {
        lessons.remove(lesson);
        lesson.setLearner(null);
    }

    public String getName() {
        return name;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public LicenseClass getLicenseClass() {
        return licenseClass;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public List<DrivingLesson> getLessons() {
        return Collections.unmodifiableList(lessons);
    }
}
