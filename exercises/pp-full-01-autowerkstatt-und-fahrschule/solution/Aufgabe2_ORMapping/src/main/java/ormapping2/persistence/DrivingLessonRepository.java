package ormapping2.persistence;

import ormapping2.model.DrivingLesson;
import ormapping2.model.Instructor;
import ormapping2.model.Learner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DrivingLessonRepository extends JpaRepository<DrivingLesson, Long> {

    /** count is never null. */
    @Query("select count(l) from DrivingLesson l where l.learner.instructor = :instructor")
    long countByInstructor(@Param("instructor") Instructor instructor);

    /** sum over no rows is null: Long, not long. */
    @Query("select sum(l.durationMinutes) from DrivingLesson l where l.learner = :learner")
    Long totalMinutes(@Param("learner") Learner learner);
}
