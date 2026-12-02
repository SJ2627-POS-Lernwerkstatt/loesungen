package ormapping.courses.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ormapping.courses.model.Course;
import ormapping.courses.model.CourseLevel;

import java.time.LocalDate;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByLevelAndStartsOnAfterOrderByStartsOnAsc(CourseLevel level, LocalDate day);

    /** Courses with as many enrollments as places (or more), sorted by title. */
    @Query("""
            select c from Course c
            where (select count(e) from Enrollment e where e.course = c) >= c.capacity
            order by c.title""")
    List<Course> findFullyBooked();
}
