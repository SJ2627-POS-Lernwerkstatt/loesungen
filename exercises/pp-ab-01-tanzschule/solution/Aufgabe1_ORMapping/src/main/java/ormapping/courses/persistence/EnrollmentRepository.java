package ormapping.courses.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ormapping.courses.model.Course;
import ormapping.courses.model.Dancer;
import ormapping.courses.model.Enrollment;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    long countByCourse(Course course);

    /** The dancers of a course, sorted by last name and first name. */
    @Query("""
            select e.dancer from Enrollment e
            where e.course = :course
            order by e.dancer.lastName, e.dancer.firstName""")
    List<Dancer> findDancersOf(@Param("course") Course course);

    /** Dancers with at least one unpaid fee, each once, sorted by email. */
    @Query("select distinct e.dancer from Enrollment e where e.feePaid = false order by e.dancer.email")
    List<Dancer> findWithOpenFees();
}
