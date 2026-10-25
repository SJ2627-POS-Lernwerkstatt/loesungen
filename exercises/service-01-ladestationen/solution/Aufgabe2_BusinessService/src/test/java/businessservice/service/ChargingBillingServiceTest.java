package businessservice.service;

import businessservice.model.ChargingSession;
import businessservice.model.ChargingStation;
import businessservice.model.Operator;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ChargingBillingServiceTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 11, 2, 8, 0);
    private static final Operator WIEN_ENERGIE = new Operator("Wien Energie");
    private static final Operator SMATRICS = new Operator("Smatrics");
    private static final List<ChargingStation> STATIONS = List.of(
            new ChargingStation("W-001", WIEN_ENERGIE, 22),
            new ChargingStation("W-100", WIEN_ENERGIE, 150),
            new ChargingStation("S-001", SMATRICS, 50));

    private final ChargingBillingService service = new ChargingBillingService(STATIONS);

    private static ChargingSession session(String station, long minutes, int energyWh) {
        return new ChargingSession(station, "W-12345A", START, START.plusMinutes(minutes), energyWh);
    }

    @Test
    void verify_revenue_for_operator() {
        List<ChargingSession> sessions = List.of(
                session("W-001", 60, 10000),   // 390
                session("W-100", 30, 30000),   // 1770
                session("W-001", 1, 2000),     // discarded
                session("W-001", 250, 5000),   // 195 + 100 blocking
                session("S-001", 60, 10000));  // other operator

        assertThat(service.revenueCentsForOperator(sessions, WIEN_ENERGIE)).isEqualTo(390 + 1770 + 295);
        assertThat(service.revenueCentsForOperator(sessions, SMATRICS)).isEqualTo(590);
    }

    @Test
    void verify_revenue_without_sessions() {
        assertThat(service.revenueCentsForOperator(List.of(), WIEN_ENERGIE)).isZero();
    }

    @Test
    void verify_energy_for_station() {
        List<ChargingSession> sessions = List.of(
                session("W-001", 60, 10000),
                session("W-001", 1, 2000),     // discarded
                session("W-100", 30, 30000));

        assertThat(service.energyWhForStation(sessions, "W-001")).isEqualTo(10000);
    }

    @Test
    void verify_unknown_station() {
        assertThatThrownBy(() -> service.energyWhForStation(List.of(), "X-999"))
                .isInstanceOf(UnknownStationException.class)
                .hasMessageContaining("X-999");
        assertThatThrownBy(() -> service.revenueCentsForOperator(List.of(session("X-999", 60, 1000)), SMATRICS))
                .isInstanceOf(UnknownStationException.class);
    }

    @Test
    void verify_invalid_session() {
        assertThatThrownBy(() -> new ChargingSession("W-001", "W-1", START, START.minusMinutes(1), 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ChargingSession("W-001", "W-1", START, START, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
