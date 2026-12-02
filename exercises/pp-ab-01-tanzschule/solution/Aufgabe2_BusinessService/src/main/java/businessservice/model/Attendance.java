package businessservice.model;

import java.time.LocalDate;
import java.util.Objects;

/** One dancer at one lesson of a course. */
public record Attendance(String dancer, LocalDate lessonDate, AttendanceStatus status) {

    public Attendance {
        Objects.requireNonNull(dancer, "dancer");
        Objects.requireNonNull(lessonDate, "lessonDate");
        Objects.requireNonNull(status, "status");
        if (dancer.isBlank()) {
            throw new IllegalArgumentException("dancer must not be blank");
        }
    }
}
