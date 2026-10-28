package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public record RegistrationView(
        long id,
        @JsonProperty("camp-id") String campId,
        ChildDto child,
        GuardianDto guardian,
        String notes,
        @JsonProperty("registered-at") LocalDateTime registeredAt) {
}
