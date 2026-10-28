package businessservice.service;

import java.time.LocalDate;

public record InvoiceDto(
        String meterId,
        String customer,
        LocalDate from,
        LocalDate to,
        long consumedKwh,
        long fedInKwh,
        long baseFeeCents,
        long energyCents,
        long feedInCreditCents,
        long totalCents) {
}
