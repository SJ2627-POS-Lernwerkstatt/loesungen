package businessservice.service;

import businessservice.model.Customer;
import businessservice.model.Purchase;
import businessservice.model.Tier;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/** Decides about tier changes; the points come from the {@link BonusCalculator}. */
public class TierService {

    static final long SILVER_POINTS = 2000;
    static final long GOLD_POINTS = 5000;

    private final BonusCalculator calculator;

    public TierService(BonusCalculator calculator) {
        this.calculator = Objects.requireNonNull(calculator, "calculator");
    }

    /** Points of the last 12 months (both ends included), counted with the customer's current tier. */
    public long pointsOfLastYear(Customer customer, List<Purchase> purchases, LocalDate today) {
        LocalDate first = today.minusYears(1);
        return purchasesOf(customer, purchases, today).stream()
                .filter(purchase -> !purchase.date().isBefore(first))
                .mapToLong(purchase -> calculator.points(purchase, customer.tier()))
                .sum();
    }

    public Tier newTier(Customer customer, List<Purchase> purchases, LocalDate today) {
        List<Purchase> own = purchasesOf(customer, purchases, today);
        LocalDate activeSince = today.minusYears(2);
        boolean active = own.stream().anyMatch(purchase -> !purchase.date().isBefore(activeSince));
        if (!active) {
            return Tier.BASIC;
        }
        long points = pointsOfLastYear(customer, purchases, today);
        Tier reached = points >= GOLD_POINTS ? Tier.GOLD : points >= SILVER_POINTS ? Tier.SILVER : Tier.BASIC;
        return reached.compareTo(customer.tier()) > 0 ? reached : customer.tier();
    }

    /** New tier of every customer: tier -> customer ids, sorted; every tier is a key. */
    public Map<Tier, List<String>> reviewTiers(List<Customer> customers, List<Purchase> purchases, LocalDate today) {
        Set<String> known = customers.stream().map(Customer::id).collect(Collectors.toSet());
        purchases.stream()
                .filter(purchase -> !known.contains(purchase.customerId()))
                .findFirst()
                .ifPresent(purchase -> {
                    throw new UnknownCustomerException(purchase.customerId());
                });

        Map<Tier, List<String>> review = new EnumMap<>(Tier.class);
        for (Tier tier : Tier.values()) {
            review.put(tier, new ArrayList<>());
        }
        for (Customer customer : customers) {
            review.get(newTier(customer, purchases, today)).add(customer.id());
        }
        review.replaceAll((tier, ids) -> ids.stream().sorted().toList());
        return review;
    }

    /** Purchases of the customer up to today; later ones are ignored. */
    private static List<Purchase> purchasesOf(Customer customer, List<Purchase> purchases, LocalDate today) {
        return purchases.stream()
                .filter(purchase -> purchase.customerId().equals(customer.id()))
                .filter(purchase -> !purchase.date().isAfter(today))
                .toList();
    }
}
