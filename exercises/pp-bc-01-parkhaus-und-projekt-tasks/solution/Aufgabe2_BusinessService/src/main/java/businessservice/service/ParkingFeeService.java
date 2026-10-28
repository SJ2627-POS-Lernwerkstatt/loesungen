package businessservice.service;

import businessservice.model.ParkingExit;
import businessservice.model.ParkingTicket;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ParkingFeeService {

    private final Map<String, ParkingTicket> tickets;
    private final Set<String> subscriberPlates;
    private final ParkingRules rules;

    public ParkingFeeService(List<ParkingTicket> tickets, Set<String> subscriberPlates) {
        this(tickets, subscriberPlates, new ParkingRules());
    }

    ParkingFeeService(List<ParkingTicket> tickets, Set<String> subscriberPlates, ParkingRules rules) {
        this.tickets = Objects.requireNonNull(tickets, "tickets").stream()
                .collect(Collectors.toUnmodifiableMap(ParkingTicket::number, Function.identity()));
        this.subscriberPlates = Set.copyOf(subscriberPlates);
        this.rules = rules;
    }

    public long feeCents(ParkingExit exit) {
        ParkingTicket ticket = tickets.get(exit.ticketNumber());
        if (ticket == null) {
            throw new UnknownTicketException(exit.ticketNumber());
        }
        long fee = rules.feeCents(ticket.entry(), exit.time());
        return subscriberPlates.contains(ticket.licensePlate()) ? 0 : fee;
    }

    public Map<LocalDate, Long> revenuePerDay(List<ParkingExit> exits) {
        Set<String> seen = new HashSet<>();
        for (ParkingExit exit : exits) {
            if (!seen.add(exit.ticketNumber())) {
                throw new DuplicateExitException(exit.ticketNumber());
            }
        }
        return exits.stream().collect(Collectors.groupingBy(
                exit -> exit.time().toLocalDate(), TreeMap::new, Collectors.summingLong(this::feeCents)));
    }
}
