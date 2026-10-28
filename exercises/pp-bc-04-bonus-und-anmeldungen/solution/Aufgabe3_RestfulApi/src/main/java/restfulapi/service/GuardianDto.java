package restfulapi.service;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record GuardianDto(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotNull @Pattern(regexp = GuardianDto.PHONE) String phone) {

    /** Digits and spaces, optionally a leading +, 6 to 20 characters. */
    public static final String PHONE = "\\+?[0-9 ]{6,20}";
}
