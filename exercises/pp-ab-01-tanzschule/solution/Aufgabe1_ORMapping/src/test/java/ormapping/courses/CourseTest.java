package ormapping.courses;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import ormapping.courses.model.Course;
import ormapping.courses.model.CourseLevel;
import ormapping.courses.model.Dancer;
import ormapping.courses.model.Enrollment;
import ormapping.courses.persistence.CourseRepository;
import ormapping.courses.persistence.DancerRepository;
import ormapping.courses.persistence.EnrollmentRepository;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class CourseTest {

    private static final LocalDate START = LocalDate.of(2027, 2, 1);
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);

    @Autowired
    private TestEntityManager em;

    @Autowired
    private CourseRepository courses;

    @Autowired
    private DancerRepository dancers;

    @Autowired
    private EnrollmentRepository enrollments;

    private void flushAndClear() {
        em.flush();
        em.clear();
    }

    private Course course(String title, CourseLevel level, LocalDate startsOn, int capacity) {
        return courses.saveAndFlush(new Course(title, level, startsOn, capacity));
    }

    private Dancer dancer(String first, String last) {
        return dancers.saveAndFlush(new Dancer(first, last, first.toLowerCase() + "." + last.toLowerCase() + "@example.at"));
    }

    private Enrollment enroll(Course course, Dancer dancer) {
        return enrollments.saveAndFlush(new Enrollment(course, dancer, TODAY));
    }

    @Nested
    class Mapping {

        @Test
        void verify_enrollment_is_saved_and_read_with_course_and_dancer() {
            Course waltz = course("Wiener Walzer", CourseLevel.BEGINNER, START, 12);
            Dancer anna = dancer("Anna", "Huber");
            Long id = enroll(waltz, anna).getId();
            flushAndClear();

            Enrollment read = enrollments.findById(id).orElseThrow();
            assertThat(read.getEnrolledOn()).isEqualTo(TODAY);
            assertThat(read.getFeePaid()).isFalse();
            assertThat(read.getCourse().getTitle()).isEqualTo("Wiener Walzer");
            assertThat(read.getCourse().getLevel()).isEqualTo(CourseLevel.BEGINNER);
            assertThat(read.getCourse().getStartsOn()).isEqualTo(START);
            assertThat(read.getCourse().getCapacity()).isEqualTo(12);
            assertThat(read.getDancer().getEmail()).isEqualTo("anna.huber@example.at");
        }

        @Test
        void verify_fee_paid_is_stored() {
            Enrollment enrollment = new Enrollment(course("Tango", CourseLevel.ADVANCED, START, 8), dancer("Anna", "Huber"), TODAY);
            enrollment.markFeePaid();
            Long id = enrollments.saveAndFlush(enrollment).getId();
            flushAndClear();

            assertThat(enrollments.findById(id).orElseThrow().getFeePaid()).isTrue();
        }

        @Test
        void verify_level_is_stored_as_code() {
            Long id = course("Tango", CourseLevel.INTERMEDIATE, START, 8).getId();

            Object level = em.getEntityManager().createNativeQuery("select level from course where id = ?1")
                    .setParameter(1, id).getSingleResult();
            assertThat(level).hasToString("I");
            assertThat(SchemaSupport.columnType(em.getEntityManager(), "course", "level")).isEqualTo("CHARACTER VARYING(1) not null");
        }

        @Test
        void verify_named_constraints_exist() {
            assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "enrollment", "uk_enrollment_course_dancer")).isTrue();
            assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "enrollment", "fk_enrollment_course")).isTrue();
            assertThat(SchemaSupport.constraintExists(em.getEntityManager(), "enrollment", "fk_enrollment_dancer")).isTrue();
        }

        @Test
        void verify_column_types() {
            assertThat(SchemaSupport.columnType(em.getEntityManager(), "course", "title")).isEqualTo("CHARACTER VARYING(80) not null");
            assertThat(SchemaSupport.columnType(em.getEntityManager(), "dancer", "email")).isEqualTo("CHARACTER VARYING(120) not null");
            assertThat(SchemaSupport.columnType(em.getEntityManager(), "enrollment", "fee_paid")).isEqualTo("BOOLEAN not null");
        }
    }

    @Nested
    class Constraints {

        @Test
        void verify_dancer_is_enrolled_in_a_course_only_once() {
            Course waltz = course("Wiener Walzer", CourseLevel.BEGINNER, START, 12);
            Dancer anna = dancer("Anna", "Huber");
            enroll(waltz, anna);

            assertThatThrownBy(() -> enroll(waltz, anna)).isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        void verify_same_dancer_in_another_course_is_allowed() {
            Dancer anna = dancer("Anna", "Huber");
            enroll(course("Wiener Walzer", CourseLevel.BEGINNER, START, 12), anna);
            enroll(course("Tango", CourseLevel.ADVANCED, START, 8), anna);

            assertThat(enrollments.count()).isEqualTo(2);
        }

        @Test
        void verify_email_is_unique() {
            dancers.saveAndFlush(new Dancer("Anna", "Huber", "anna@example.at"));

            assertThatThrownBy(() -> dancers.saveAndFlush(new Dancer("Anna", "Berger", "anna@example.at")))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        void verify_enrollment_without_course_is_rejected() {
            Dancer anna = dancer("Anna", "Huber");

            assertThatThrownBy(() -> enrollments.saveAndFlush(new Enrollment(null, anna, TODAY)))
                    .isInstanceOf(ConstraintViolationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 41})
        void verify_capacity_outside_1_to_40_is_rejected(int capacity) {
            assertThatThrownBy(() -> course("Tango", CourseLevel.ADVANCED, START, capacity))
                    .isInstanceOf(ConstraintViolationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 40})
        void verify_capacity_at_the_limits_is_accepted(int capacity) {
            assertThat(course("Tango", CourseLevel.ADVANCED, START, capacity).getId()).isNotNull();
        }

        @Test
        void verify_invalid_email_is_rejected() {
            assertThatThrownBy(() -> dancers.saveAndFlush(new Dancer("Anna", "Huber", "keine-adresse")))
                    .isInstanceOf(ConstraintViolationException.class);
        }
    }

    @Nested
    class Queries {

        private Course waltz;
        private Course tango;
        private Dancer anna;
        private Dancer ben;
        private Dancer clara;

        @BeforeEach
        void data() {
            waltz = course("Wiener Walzer", CourseLevel.BEGINNER, START, 3);
            tango = course("Tango", CourseLevel.ADVANCED, START.plusDays(7), 2);
            anna = dancer("Anna", "Huber");
            ben = dancer("Ben", "Aigner");
            clara = dancer("Clara", "Aigner");
        }

        @Test
        void verify_count_by_course() {
            enroll(waltz, anna);
            enroll(waltz, ben);
            enroll(tango, anna);

            assertThat(enrollments.countByCourse(waltz)).isEqualTo(2);
            assertThat(enrollments.countByCourse(tango)).isEqualTo(1);
            assertThat(enrollments.countByCourse(course("Salsa", CourseLevel.BEGINNER, START, 10))).isZero();
        }

        @Test
        void verify_dancers_of_a_course_are_sorted_by_last_and_first_name() {
            enroll(waltz, anna);
            enroll(waltz, clara);
            enroll(waltz, ben);
            enroll(tango, anna);
            flushAndClear();

            assertThat(enrollments.findDancersOf(waltz)).extracting(Dancer::getFirstName)
                    .containsExactly("Ben", "Clara", "Anna");
            assertThat(enrollments.findDancersOf(tango)).extracting(Dancer::getFirstName).containsExactly("Anna");
        }

        @Test
        void verify_open_fees_list_each_dancer_once() {
            enroll(waltz, anna);
            enroll(tango, anna);
            Enrollment paid = new Enrollment(waltz, ben, TODAY);
            paid.markFeePaid();
            enrollments.saveAndFlush(paid);
            flushAndClear();

            assertThat(enrollments.findWithOpenFees()).extracting(Dancer::getFirstName).containsExactly("Anna");
        }

        @Test
        void verify_fully_booked_counts_exactly_at_capacity() {
            enroll(tango, anna);
            assertThat(courses.findFullyBooked()).isEmpty();

            enroll(tango, ben);
            enroll(waltz, anna);
            enroll(waltz, ben);
            assertThat(courses.findFullyBooked()).extracting(Course::getTitle).containsExactly("Tango");

            enroll(waltz, clara);
            assertThat(courses.findFullyBooked()).extracting(Course::getTitle).containsExactly("Tango", "Wiener Walzer");
        }

        @Test
        void verify_courses_by_level_start_strictly_after_the_day() {
            Course later = course("Walzer II", CourseLevel.BEGINNER, START.plusDays(14), 10);
            course("Walzer alt", CourseLevel.BEGINNER, START.minusDays(30), 10);

            assertThat(courses.findByLevelAndStartsOnAfterOrderByStartsOnAsc(CourseLevel.BEGINNER, START.minusDays(1)))
                    .containsExactly(waltz, later);
            assertThat(courses.findByLevelAndStartsOnAfterOrderByStartsOnAsc(CourseLevel.BEGINNER, START))
                    .containsExactly(later);
        }
    }
}
