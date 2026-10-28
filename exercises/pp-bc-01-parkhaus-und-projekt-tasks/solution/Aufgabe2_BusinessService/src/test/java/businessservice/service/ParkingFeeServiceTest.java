package businessservice.service;

import businessservice.model.ParkingExit;
import businessservice.model.ParkingTicket;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

class ParkingFeeServiceTest {

    private static final LocalDateTime MONDAY = LocalDateTime.of(2026, 11, 2, 8, 0);
    private static final List<ParkingTicket> TICKETS = List.of(
            new ParkingTicket("T-1", "W-12345A", MONDAY),
            new ParkingTicket("T-2", "W-777B", MONDAY.plusHours(1)),
            new ParkingTicket("T-3", "S-ABO1", MONDAY),            // subscriber
            new ParkingTicket("T-4", "L-42C", MONDAY.plusHours(10)));

    private final ParkingFeeService service = new ParkingFeeService(TICKETS, Set.of("S-ABO1"));

    @Test
    void verify_fee() {
        assertThat(service.feeCents(new ParkingExit("T-1", MONDAY.plusMinutes(45)))).isEqualTo(300);
    }

    @Test
    void verify_subscriber_parks_for_free() {
        assertThat(service.feeCents(new ParkingExit("T-3", MONDAY.plusHours(5)))).isZero();
    }

    @Test
    void verify_unknown_ticket() {
        assertThatThrownBy(() -> service.feeCents(new ParkingExit("T-99", MONDAY)))
                .isInstanceOf(UnknownTicketException.class)
                .hasMessageContaining("T-99");
    }

    @Test
    void verify_revenue_per_day_sorted_by_date() {
        List<ParkingExit> exits = List.of(
                new ParkingExit("T-4", MONDAY.plusDays(1).plusMinutes(30)), // Mon 18:00 - Tue 08:30: 2750, capped 1800
                new ParkingExit("T-1", MONDAY.plusMinutes(45)),             // Mon -> 300
                new ParkingExit("T-2", MONDAY.plusHours(1).plusMinutes(10)),// Mon -> 0 (free minutes)
                new ParkingExit("T-3", MONDAY.plusHours(3)));               // Mon, subscriber -> 0

        assertThat(service.revenuePerDay(exits))
                .containsExactly(
                        entry(LocalDate.of(2026, 11, 2), 300L),
                        entry(LocalDate.of(2026, 11, 3), 1800L));
    }

    @Test
    void verify_revenue_without_exits() {
        assertThat(service.revenuePerDay(List.of())).isEmpty();
    }

    @Test
    void verify_ticket_exits_twice() {
        List<ParkingExit> exits = List.of(
                new ParkingExit("T-1", MONDAY.plusMinutes(45)),
                new ParkingExit("T-1", MONDAY.plusMinutes(50)));

        assertThatThrownBy(() -> service.revenuePerDay(exits))
                .isInstanceOf(DuplicateExitException.class)
                .hasMessageContaining("T-1");
    }

    @Test
    void verify_invalid_ticket() {
        assertThatThrownBy(() -> new ParkingTicket(" ", "W-1", MONDAY))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ParkingTicket("T-9", null, MONDAY))
                .isInstanceOf(NullPointerException.class);
    }
}
