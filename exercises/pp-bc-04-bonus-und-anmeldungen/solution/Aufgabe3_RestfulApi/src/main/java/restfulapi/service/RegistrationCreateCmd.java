package restfulapi.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** {@code @Valid} makes Bean Validation check the nested objects too. */
public record RegistrationCreateCmd(
        @NotNull @Valid ChildDto child,
        @NotNull @Valid GuardianDto guardian,
        @Size(max = 500) String notes) {
}
