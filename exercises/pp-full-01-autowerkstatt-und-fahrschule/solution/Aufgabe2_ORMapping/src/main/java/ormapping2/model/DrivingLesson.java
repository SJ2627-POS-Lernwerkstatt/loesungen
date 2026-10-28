package ormapping2.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;

@Entity
public class DrivingLesson extends AbstractPersistable<Long> {

    @NotNull
    @Column(nullable = false)
    private LocalDate date;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer durationMinutes;

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String topic;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "learner_id", nullable = false, foreignKey = @ForeignKey(name = "fk_driving_lesson_learner"))
    private Learner learner;

    protected DrivingLesson() {
    }

    public DrivingLesson(LocalDate date, Integer durationMinutes, String topic) {
        this.date = date;
        this.durationMinutes = durationMinutes;
        this.topic = topic;
    }

    /** Only via {@link Learner#addLesson}, which keeps both sides in sync. */
    void setLearner(Learner learner) {
        this.learner = learner;
    }

    public LocalDate getDate() {
        return date;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public String getTopic() {
        return topic;
    }

    public Learner getLearner() {
        return learner;
    }
}
