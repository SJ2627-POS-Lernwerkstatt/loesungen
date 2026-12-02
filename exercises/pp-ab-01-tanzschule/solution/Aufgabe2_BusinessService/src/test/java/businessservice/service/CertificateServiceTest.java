package businessservice.service;

import businessservice.model.Attendance;
import businessservice.model.AttendanceStatus;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static businessservice.model.AttendanceStatus.ABSENT;
import static businessservice.model.AttendanceStatus.EXCUSED;
import static businessservice.model.AttendanceStatus.PRESENT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CertificateServiceTest {

    private static final LocalDate FIRST_LESSON = LocalDate.of(2027, 2, 1);

    private final CertificateService service = new CertificateService();

    /** Attendances of one dancer in consecutive weekly lessons, in the given order. */
    private static List<Attendance> lessons(String dancer, AttendanceStatus... statuses) {
        List<Attendance> result = new ArrayList<>();
        for (int i = 0; i < statuses.length; i++) {
            result.add(new Attendance(dancer, FIRST_LESSON.plusWeeks(i), statuses[i]));
        }
        return result;
    }

    /** One dancer with the given counts, in a course of 'present + excused + absent' recorded lessons. */
    private static List<Attendance> dancer(String name, int present, int excused, int absent) {
        List<AttendanceStatus> statuses = new ArrayList<>();
        for (int i = 0; i < present; i++) statuses.add(PRESENT);
        for (int i = 0; i < excused; i++) statuses.add(EXCUSED);
        for (int i = 0; i < absent; i++) statuses.add(ABSENT);
        return lessons(name, statuses.toArray(AttendanceStatus[]::new));
    }

    @Nested
    class GoodCases {

        @Test
        void verify_certificate_with_present_lessons_and_percent() {
            assertThat(service.certificates(dancer("Anna", 9, 0, 1), 10))
                    .containsExactly(new CertificateDto("Anna", 9, 90));
        }

        @Test
        void verify_sorted_by_percent_descending_then_by_name() {
            List<Attendance> all = new ArrayList<>();
            all.addAll(dancer("Clara", 8, 0, 0));
            all.addAll(dancer("Ben", 6, 0, 2));
            all.addAll(dancer("Anna", 6, 0, 2));
            all.addAll(dancer("David", 7, 0, 1));

            assertThat(service.certificates(all, 8)).containsExactly(
                    new CertificateDto("Clara", 8, 100),
                    new CertificateDto("David", 7, 87),
                    new CertificateDto("Anna", 6, 75),
                    new CertificateDto("Ben", 6, 75));
        }

        @Test
        void verify_excused_lessons_do_not_count() {
            // 6 of 10 lessons present, 2 excused: 6 of 8 = 75 %
            assertThat(service.certificates(dancer("Anna", 6, 2, 2), 10))
                    .containsExactly(new CertificateDto("Anna", 6, 75));
        }

        @Test
        void verify_missing_records_count_as_absent() {
            // only 6 lessons recorded, the course had 8: 6 of 8 = 75 %, 6 of 9 would not be enough
            assertThat(service.certificates(dancer("Anna", 6, 0, 0), 8)).hasSize(1);
            assertThat(service.certificates(dancer("Anna", 6, 0, 0), 9)).isEmpty();
        }
    }

    @Nested
    class EdgeCases {

        @ParameterizedTest(name = "{0} of {1} lessons -> {2}")
        @CsvSource({"3, 4, true", "2, 3, false", "74, 99, false", "75, 100, true", "1, 1, true", "0, 1, false"})
        void verify_threshold_of_75_percent(int present, int lessons, boolean certificate) {
            assertThat(service.certificates(dancer("Anna", present, 0, 0), lessons)).hasSize(certificate ? 1 : 0);
        }

        @Test
        void verify_percent_is_rounded_down() {
            // 5 of 6 = 83.3 %, 7 of 8 = 87.5 %
            assertThat(service.certificates(dancer("Anna", 5, 0, 1), 6)).extracting(CertificateDto::percent).containsExactly(83);
            assertThat(service.certificates(dancer("Anna", 7, 0, 1), 8)).extracting(CertificateDto::percent).containsExactly(87);
        }

        @Test
        void verify_no_attendances_no_certificates() {
            assertThat(service.certificates(List.of(), 10)).isEmpty();
        }

        @Test
        void verify_always_excused_gets_no_certificate() {
            assertThat(service.certificates(dancer("Anna", 0, 4, 0), 4)).isEmpty();
        }

        @Test
        void verify_same_day_for_different_dancers_is_fine() {
            List<Attendance> all = new ArrayList<>(dancer("Anna", 1, 0, 0));
            all.addAll(dancer("Ben", 1, 0, 0));

            assertThat(service.certificates(all, 1)).extracting(CertificateDto::dancer).containsExactly("Anna", "Ben");
        }

        @Test
        void verify_order_of_the_input_does_not_matter() {
            List<Attendance> all = new ArrayList<>(dancer("Anna", 3, 0, 1));
            all.addAll(dancer("Ben", 4, 0, 0));
            List<Attendance> reversed = new ArrayList<>(all.reversed());

            assertThat(service.certificates(reversed, 4)).isEqualTo(service.certificates(all, 4));
        }
    }

    @Nested
    class ExceptionCases {

        @ParameterizedTest
        @ValueSource(ints = {0, -1})
        void verify_course_without_lessons_is_rejected(int lessons) {
            assertThatThrownBy(() -> service.certificates(List.of(), lessons)).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void verify_same_dancer_twice_on_one_day_is_rejected() {
            List<Attendance> all = new ArrayList<>(dancer("Anna", 2, 0, 0));
            all.add(new Attendance("Anna", FIRST_LESSON, ABSENT));

            assertThatThrownBy(() -> service.certificates(all, 4))
                    .isInstanceOf(DuplicateAttendanceException.class)
                    .hasMessageContaining("Anna")
                    .hasMessageContaining("2027-02-01");
        }

        @Test
        void verify_more_attendances_than_lessons_are_rejected() {
            assertThatThrownBy(() -> service.certificates(dancer("Anna", 5, 0, 0), 4))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void verify_attendance_needs_all_values() {
            assertThatThrownBy(() -> new Attendance(null, FIRST_LESSON, PRESENT)).isInstanceOf(NullPointerException.class);
            assertThatThrownBy(() -> new Attendance(" ", FIRST_LESSON, PRESENT)).isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> new Attendance("Anna", null, PRESENT)).isInstanceOf(NullPointerException.class);
            assertThatThrownBy(() -> new Attendance("Anna", FIRST_LESSON, null)).isInstanceOf(NullPointerException.class);
        }
    }
}
