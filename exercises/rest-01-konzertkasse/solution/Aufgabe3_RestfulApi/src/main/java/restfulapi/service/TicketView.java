package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TicketView(
        @JsonProperty("ticket-number") String ticketNumber,
        String holder,
        String category) {
}
