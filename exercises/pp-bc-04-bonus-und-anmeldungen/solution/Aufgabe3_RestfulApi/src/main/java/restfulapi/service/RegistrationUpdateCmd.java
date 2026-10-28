package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** PATCH: a missing field (null) stays unchanged. */
public record RegistrationUpdateCmd(
        @JsonProperty("guardian-email") @Email String guardianEmail,
        @JsonProperty("guardian-phone") @Pattern(regexp = GuardianDto.PHONE) String guardianPhone,
        @Size(max = 500) String notes) {
}
