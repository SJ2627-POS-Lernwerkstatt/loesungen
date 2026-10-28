package businessservice.service;

import java.time.LocalDate;

public record InvoiceSummaryDto(LocalDate from, LocalDate to, long totalCents) {
}
