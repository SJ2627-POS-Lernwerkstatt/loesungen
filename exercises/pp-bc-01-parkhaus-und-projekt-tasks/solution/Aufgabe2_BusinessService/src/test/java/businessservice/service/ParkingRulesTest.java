package businessservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ParkingRulesTest {

    private static final LocalDateTime MORNING = LocalDateTime.of(2026, 11, 2, 8, 0);

    private final ParkingRules rules = new ParkingRules();

    @ParameterizedTest(name = "{0} min -> {1} cent")
    @CsvSource({
            "0, 0",       // drive through
            "15, 0",      // free minutes, boundary
            "16, 150",    // first block
            "30, 150",    // exactly one block
            "31, 300",    // started second block
            "720, 1800"   // 12 h day rate = 3600, capped
    })
    void verify_fee_by_duration_during_the_day(long minutes, long expectedCents) {
        assertThat(rules.feeCents(MORNING, MORNING.plusMinutes(minutes))).isEqualTo(expectedCents);
    }

    @Test
    void verify_block_rate_switches_at_22_and_6() {
        LocalDateTime evening = LocalDateTime.of(2026, 11, 2, 21, 30);
        LocalDateTime earlyMorning = LocalDateTime.of(2026, 11, 3, 5, 30);

        assertThat(rules.feeCents(evening, evening.plusMinutes(60))).isEqualTo(150 + 50);
        assertThat(rules.feeCents(earlyMorning, earlyMorning.plusMinutes(60))).isEqualTo(50 + 150);
    }

    @Test
    void verify_night_only() {
        LocalDateTime night = LocalDateTime.of(2026, 11, 2, 22, 0);

        assertThat(rules.feeCents(night, night.plusHours(8))).isEqualTo(16 * 50);
    }

    @Test
    void verify_cap_only_when_exceeded() {
        LocalDateTime evening = LocalDateTime.of(2026, 11, 2, 20, 0);

        // 4 day blocks (20:00-21:30) + 16 night blocks
        assertThat(rules.feeCents(evening, evening.plusHours(10))).isEqualTo(4 * 150 + 16 * 50);
    }

    @Test
    void verify_cap_per_started_24_hours() {
        assertThat(rules.feeCents(MORNING, MORNING.plusHours(24))).isEqualTo(1800);
        assertThat(rules.feeCents(MORNING, MORNING.plusHours(24).plusMinutes(1))).isEqualTo(1800 + 150);
        assertThat(rules.feeCents(MORNING, MORNING.plusHours(48))).isEqualTo(2 * 1800);
    }

    @Test
    void verify_exit_before_entry() {
        assertThatThrownBy(() -> rules.feeCents(MORNING, MORNING.minusMinutes(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
