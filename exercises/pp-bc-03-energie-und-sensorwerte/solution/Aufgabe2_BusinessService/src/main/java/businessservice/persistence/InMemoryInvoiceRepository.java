package businessservice.persistence;

import businessservice.model.Invoice;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Stand-in until there is a database, so the Spring context can start. */
@Repository
public class InMemoryInvoiceRepository implements InvoiceRepository {

    private final List<Invoice> invoices = new CopyOnWriteArrayList<>();

    @Override
    public Invoice save(Invoice invoice) {
        invoices.add(invoice);
        return invoice;
    }

    @Override
    public List<Invoice> findByMeterId(String meterId) {
        return invoices.stream().filter(invoice -> invoice.meterId().equals(meterId)).toList();
    }
}
