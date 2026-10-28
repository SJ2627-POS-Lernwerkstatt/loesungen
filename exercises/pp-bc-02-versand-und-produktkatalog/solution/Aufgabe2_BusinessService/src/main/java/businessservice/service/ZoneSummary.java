package businessservice.service;

public record ZoneSummary(int orders, int parcels, long shippingCents) {

    static final ZoneSummary EMPTY = new ZoneSummary(0, 0, 0);

    ZoneSummary plus(ZoneSummary other) {
        return new ZoneSummary(orders + other.orders, parcels + other.parcels, shippingCents + other.shippingCents);
    }
}
