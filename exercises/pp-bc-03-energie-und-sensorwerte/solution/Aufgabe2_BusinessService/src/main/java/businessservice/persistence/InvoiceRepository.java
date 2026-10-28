package businessservice.persistence;

import businessservice.model.Invoice;

import java.util.List;

public interface InvoiceRepository {

    Invoice save(Invoice invoice);

    List<Invoice> findByMeterId(String meterId);
}
