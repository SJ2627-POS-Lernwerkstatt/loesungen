package restfulapi.service;

import java.time.LocalDate;

public record TaskView(String number, String title, String assignee, TaskStatus status, LocalDate due) {
}
