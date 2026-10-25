package restfulapi.service;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ParticipantDto(@NotBlank String name, @NotBlank @Email String email) {
}
