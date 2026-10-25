package restfulapi.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record SessionDto(@NotNull LocalDate date, @NotNull LocalTime from, @NotNull LocalTime to, @NotBlank String room) {
}
