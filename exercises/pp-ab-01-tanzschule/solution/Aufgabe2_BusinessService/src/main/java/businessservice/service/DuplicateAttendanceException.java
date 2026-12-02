package businessservice.service;

import java.time.LocalDate;

public class DuplicateAttendanceException extends RuntimeException {

    public DuplicateAttendanceException(String dancer, LocalDate lessonDate) {
        super("attendance of %s on %s recorded twice".formatted(dancer, lessonDate));
    }
}
