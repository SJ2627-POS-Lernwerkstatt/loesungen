package restfulapi.service;

import jakarta.validation.constraints.NotNull;

public record TaskStatusCmd(@NotNull TaskStatus status) {
}
