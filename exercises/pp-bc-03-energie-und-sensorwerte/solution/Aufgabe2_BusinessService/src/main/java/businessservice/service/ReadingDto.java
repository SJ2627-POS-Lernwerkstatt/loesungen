package businessservice.service;

import java.time.LocalDate;

/** Counter values on one day: energy drawn from the grid and energy fed in, both in kWh. */
public record ReadingDto(LocalDate date, long consumptionKwh, long feedInKwh) {
}
