package restfulapi.service;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.UUID;

public record ConcertView(
        UUID reference,
        String artist,
        String venue,
        LocalDateTime start,
        @JsonProperty("ticket-price") int ticketPrice,
        int capacity,
        @JsonProperty("tickets-sold") int ticketsSold) {
}
