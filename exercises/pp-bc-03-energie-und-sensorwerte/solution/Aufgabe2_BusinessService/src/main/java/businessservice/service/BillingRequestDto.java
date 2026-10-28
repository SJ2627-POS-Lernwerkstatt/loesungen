package businessservice.service;

public record BillingRequestDto(String meterId, ReadingDto start, ReadingDto end) {
}
