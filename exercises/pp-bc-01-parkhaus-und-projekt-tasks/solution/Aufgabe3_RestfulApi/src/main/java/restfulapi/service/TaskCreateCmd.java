package restfulapi.service;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** {@code assignee} is optional: a task may be unassigned. */
public record TaskCreateCmd(
        @NotBlank @Size(max = 120) String title,
        String assignee,
        @NotNull @FutureOrPresent LocalDate due) {
}
