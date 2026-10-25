package businessservice.service;

import businessservice.model.ChargingSession;
import businessservice.model.ChargingStation;
import businessservice.model.Operator;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ChargingBillingService {

    private final Map<String, ChargingStation> stations;
    private final ChargingRules rules;

    public ChargingBillingService(List<ChargingStation> stations) {
        this(stations, new ChargingRules());
    }

    ChargingBillingService(List<ChargingStation> stations, ChargingRules rules) {
        this.stations = Objects.requireNonNull(stations, "stations").stream()
                .collect(Collectors.toUnmodifiableMap(ChargingStation::id, Function.identity()));
        this.rules = rules;
    }

    public long revenueCentsForOperator(List<ChargingSession> sessions, Operator operator) {
        Objects.requireNonNull(operator, "operator");
        return sessions.stream()
                .filter(session -> station(session).operator().equals(operator))
                .mapToLong(session -> rules.priceCents(session, station(session)))
                .sum();
    }

    public long energyWhForStation(List<ChargingSession> sessions, String stationId) {
        if (!stations.containsKey(stationId)) {
            throw new UnknownStationException(stationId);
        }
        return sessions.stream()
                .filter(session -> session.stationId().equals(stationId))
                .filter(rules::counts)
                .mapToLong(ChargingSession::energyWh)
                .sum();
    }

    private ChargingStation station(ChargingSession session) {
        ChargingStation station = stations.get(session.stationId());
        if (station == null) {
            throw new UnknownStationException(session.stationId());
        }
        return station;
    }
}
