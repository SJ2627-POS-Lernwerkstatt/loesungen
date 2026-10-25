package businessservice.service;

public record AvailabilityDto(long screeningId, String movie, int seats, int reserved, int free) {
}
