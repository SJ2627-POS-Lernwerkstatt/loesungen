package restfulapi.service;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RentalCreateCmd(@NotBlank @Email String customer) {
}
