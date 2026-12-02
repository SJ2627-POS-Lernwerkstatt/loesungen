package ormapping.courses.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;

/** Association entity between course and dancer: a dancer is enrolled in a course at most once. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_enrollment_course_dancer",
        columnNames = {"course_id", "dancer_id"}))
public class Enrollment extends AbstractPersistable<Long> {

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id", nullable = false, foreignKey = @ForeignKey(name = "fk_enrollment_course"))
    private Course course;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "dancer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_enrollment_dancer"))
    private Dancer dancer;

    @NotNull
    @Column(nullable = false)
    private LocalDate enrolledOn;

    @NotNull
    @Column(nullable = false)
    private Boolean feePaid = false;

    protected Enrollment() {
    }

    /** A new enrollment, the fee is not yet paid. */
    public Enrollment(Course course, Dancer dancer, LocalDate enrolledOn) {
        this.course = course;
        this.dancer = dancer;
        this.enrolledOn = enrolledOn;
    }

    public void markFeePaid() {
        this.feePaid = true;
    }

    public Course getCourse() {
        return course;
    }

    public Dancer getDancer() {
        return dancer;
    }

    public LocalDate getEnrolledOn() {
        return enrolledOn;
    }

    public Boolean getFeePaid() {
        return feePaid;
    }
}
