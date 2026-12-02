package ormapping.courses.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;

@Entity
public class Course extends AbstractPersistable<Long> {

    @NotNull
    @Size(max = 80)
    @Column(length = 80, nullable = false)
    private String title;

    @NotNull
    @Column(length = 1, nullable = false)
    private CourseLevel level;

    @NotNull
    @Column(nullable = false)
    private LocalDate startsOn;

    @NotNull
    @Min(1)
    @Max(40)
    @Column(nullable = false)
    private Integer capacity;

    protected Course() {
    }

    public Course(String title, CourseLevel level, LocalDate startsOn, Integer capacity) {
        this.title = title;
        this.level = level;
        this.startsOn = startsOn;
        this.capacity = capacity;
    }

    public String getTitle() {
        return title;
    }

    public CourseLevel getLevel() {
        return level;
    }

    public LocalDate getStartsOn() {
        return startsOn;
    }

    public Integer getCapacity() {
        return capacity;
    }
}
