package businessservice.service;

import businessservice.model.Invoice;
import businessservice.model.Meter;
import businessservice.model.Tariff;
import businessservice.persistence.InvoiceRepository;
import businessservice.persistence.MeterRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class BillingService {

    private final MeterRepository meters;
    private final InvoiceRepository invoices;
    private final BillingRules rules = new BillingRules();

    public BillingService(MeterRepository meters, InvoiceRepository invoices) {
        this.meters = meters;
        this.invoices = invoices;
    }

    public InvoiceDto bill(BillingRequestDto request) {
        Meter meter = meter(request.meterId());
        ReadingDto start = request.start();
        ReadingDto end = request.end();
        if (!end.date().isAfter(start.date())) {
            throw new InvalidPeriodException(start.date(), end.date());
        }
        long consumed = difference(meter, "consumption", start.consumptionKwh(), end.consumptionKwh());
        long fedIn = difference(meter, "feed-in", start.feedInKwh(), end.feedInKwh());

        Tariff tariff = meter.tariff();
        long baseFee = rules.billedMonths(start.date(), end.date()) * tariff.baseFeePerMonthCents();
        long energy = consumed * tariff.energyPerKwhCents();
        long credit = rules.feedInCreditCents(energy, fedIn, tariff.feedInPerKwhCents());
        long total = baseFee + energy - credit;

        invoices.save(new Invoice(meter.id(), start.date(), end.date(), consumed, fedIn, total));
        return new InvoiceDto(meter.id(), meter.customer(), start.date(), end.date(),
                consumed, fedIn, baseFee, energy, credit, total);
    }

    /** All invoices of a meter, oldest first. */
    public List<InvoiceSummaryDto> invoicesFor(String meterId) {
        meter(meterId);
        return invoices.findByMeterId(meterId).stream()
                .sorted(Comparator.comparing(Invoice::from))
                .map(invoice -> new InvoiceSummaryDto(invoice.from(), invoice.to(), invoice.totalCents()))
                .toList();
    }

    private Meter meter(String meterId) {
        return meters.findById(meterId).orElseThrow(() -> new MeterNotFoundException(meterId));
    }

    private static long difference(Meter meter, String counter, long start, long end) {
        if (end < start) {
            throw new MeterRunsBackwardsException(meter.id(), counter, start, end);
        }
        return end - start;
    }
}
