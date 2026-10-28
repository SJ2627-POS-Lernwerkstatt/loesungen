package businessservice.service;

import businessservice.model.Order;
import businessservice.model.Zone;
import businessservice.persistence.OrderRepository;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class ShippingService {

    private final OrderRepository repository;
    private final ShippingRules rules;

    public ShippingService(OrderRepository repository) {
        this(repository, new ShippingRules());
    }

    ShippingService(OrderRepository repository, ShippingRules rules) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.rules = rules;
    }

    /** Cost of every parcel of the order, in the order of the parcels. */
    public Map<String, Long> parcelCosts(Order order) {
        Map<String, Long> costs = new LinkedHashMap<>();
        order.parcels().forEach(parcel -> costs.put(parcel.trackingId(), rules.parcelCents(order, parcel)));
        return costs;
    }

    public long shippingCents(Order order) {
        return parcelCosts(order).values().stream().mapToLong(Long::longValue).sum();
    }

    /** One entry for every zone, also for zones without orders that day. */
    public Map<Zone, ZoneSummary> summaryByZone(LocalDate date) {
        Map<Zone, ZoneSummary> summary = new EnumMap<>(Zone.class);
        for (Zone zone : Zone.values()) {
            summary.put(zone, ZoneSummary.EMPTY);
        }
        for (Order order : repository.findByDate(date)) {
            if (!order.date().equals(date)) {
                continue;
            }
            summary.merge(order.zone(),
                    new ZoneSummary(1, order.parcels().size(), shippingCents(order)), ZoneSummary::plus);
        }
        return summary;
    }
}
