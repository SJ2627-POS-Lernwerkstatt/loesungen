package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public record RentalView(long id, String customer, @JsonProperty("rented-at") LocalDateTime rentedAt,
                         @JsonProperty("returned-at") LocalDateTime returnedAt) {
}
