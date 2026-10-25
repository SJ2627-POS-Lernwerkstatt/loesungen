package businessservice.service;

import businessservice.model.ChargingSession;
import businessservice.model.ChargingStation;
import businessservice.model.Operator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ChargingRulesTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 11, 2, 8, 0);
    private static final Operator WIEN_ENERGIE = new Operator("Wien Energie");
    private static final ChargingStation AC_22 = new ChargingStation("W-001", WIEN_ENERGIE, 22);
    private static final ChargingStation DC_150 = new ChargingStation("W-100", WIEN_ENERGIE, 150);

    private final ChargingRules rules = new ChargingRules();

    private static ChargingSession session(long seconds, int energyWh) {
        return new ChargingSession("W-001", "W-12345A", START, START.plusSeconds(seconds), energyWh);
    }

    @ParameterizedTest(name = "{0} s → zählt: {1}")
    @CsvSource({"0, false", "119, false", "120, true", "121, true"})
    void verify_short_sessions_are_discarded(long seconds, boolean counts) {
        assertThat(rules.counts(session(seconds, 1000))).isEqualTo(counts);
    }

    @ParameterizedTest(name = "{0} Wh an {1} kW → {2} Cent")
    @CsvSource({
            "10000, 22, 390",   // AC: 39 ct/kWh
            "10000, 11, 390",
            "10000, 50, 590",   // DC: 59 ct/kWh
            "1000, 23, 59",     // 23 kW is already DC
            "1500, 22, 59",     // 58.5 rounds up
            "1400, 22, 55",     // 54.6 rounds up
            "1300, 22, 51"      // 50.7 rounds up
    })
    void verify_energy_price(int energyWh, int powerKw, long cents) {
        ChargingStation station = new ChargingStation("X", WIEN_ENERGIE, powerKw);

        assertThat(rules.energyCents(session(3600, energyWh), station)).isEqualTo(cents);
    }

    @ParameterizedTest(name = "{0} s → {1} Cent Blockiergebühr")
    @CsvSource({
            "14400, 0",     // exactly 240 minutes
            "14401, 10",    // one second more starts a minute
            "14460, 10",
            "14461, 20",
            "21600, 1200",  // 120 extra minutes = 12 euros
            "86400, 1200"   // capped
    })
    void verify_blocking_fee(long seconds, long cents) {
        assertThat(rules.blockingCents(session(seconds, 0))).isEqualTo(cents);
    }

    @Test
    void verify_discarded_session_costs_nothing() {
        assertThat(rules.priceCents(session(100, 5000), DC_150)).isZero();
    }

    @Test
    void verify_price_is_energy_plus_blocking() {
        assertThat(rules.priceCents(session(14520, 20000), AC_22)).isEqualTo(780 + 20);
    }
}
