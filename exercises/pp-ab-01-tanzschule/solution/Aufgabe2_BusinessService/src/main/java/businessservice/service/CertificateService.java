package businessservice.service;

import businessservice.model.Attendance;
import businessservice.model.AttendanceStatus;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class CertificateService {

    static final int REQUIRED_PERCENT = 75;

    /**
     * The certificates of a course with the given number of lessons: every dancer present at
     * 75 % or more of the lessons they were not excused from, best rate first, then by name.
     */
    public List<CertificateDto> certificates(List<Attendance> attendances, int lessons) {
        Objects.requireNonNull(attendances, "attendances");
        if (lessons < 1) {
            throw new IllegalArgumentException("a course has at least one lesson: " + lessons);
        }
        rejectDuplicates(attendances);

        Map<String, List<Attendance>> byDancer = attendances.stream()
                .collect(Collectors.groupingBy(Attendance::dancer));

        return byDancer.entrySet().stream()
                .map(entry -> certificate(entry.getKey(), entry.getValue(), lessons))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(CertificateDto::percent).reversed()
                        .thenComparing(CertificateDto::dancer))
                .toList();
    }

    private static void rejectDuplicates(List<Attendance> attendances) {
        Set<String> seen = new HashSet<>();
        for (Attendance attendance : attendances) {
            if (!seen.add(attendance.dancer() + "|" + attendance.lessonDate())) {
                throw new DuplicateAttendanceException(attendance.dancer(), attendance.lessonDate());
            }
        }
    }

    /** The certificate of one dancer, or null if the dancer does not get one. */
    private static CertificateDto certificate(String dancer, List<Attendance> own, int lessons) {
        if (own.size() > lessons) {
            throw new IllegalArgumentException("%s has %d attendances, the course only %d lessons"
                    .formatted(dancer, own.size(), lessons));
        }
        int present = count(own, AttendanceStatus.PRESENT);
        int counted = lessons - count(own, AttendanceStatus.EXCUSED);
        if (counted == 0) {
            return null;
        }
        int percent = present * 100 / counted;
        return percent >= REQUIRED_PERCENT ? new CertificateDto(dancer, present, percent) : null;
    }

    private static int count(List<Attendance> attendances, AttendanceStatus status) {
        return (int) attendances.stream().filter(a -> a.status() == status).count();
    }
}
