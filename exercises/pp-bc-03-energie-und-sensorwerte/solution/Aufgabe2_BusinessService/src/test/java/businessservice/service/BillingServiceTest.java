package businessservice.service;

import businessservice.model.Invoice;
import businessservice.model.Meter;
import businessservice.model.Tariff;
import businessservice.persistence.InvoiceRepository;
import businessservice.persistence.MeterRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BillingServiceTest {

    private static final Tariff HOME = new Tariff("HOME", 450, 25, 8);
    private static final Meter METER = new Meter("AT-001", "Familie Berger", HOME);
    private static final LocalDate JAN = LocalDate.of(2026, 1, 1);
    private static final LocalDate JUL = LocalDate.of(2026, 7, 1);

    @Mock
    private MeterRepository meters;

    @Mock
    private InvoiceRepository invoices;

    @InjectMocks
    private BillingService service;

    @Captor
    private ArgumentCaptor<Invoice> saved;

    private static BillingRequestDto request(LocalDate from, long c1, long f1, LocalDate to, long c2, long f2) {
        return new BillingRequestDto("AT-001", new ReadingDto(from, c1, f1), new ReadingDto(to, c2, f2));
    }

    @Nested
    class Bill {

        @Test
        void verify_invoice() {
            when(meters.findById("AT-001")).thenReturn(Optional.of(METER));

            InvoiceDto invoice = service.bill(request(JAN, 10_000, 500, JUL, 11_800, 1_100));

            assertThat(invoice).isEqualTo(new InvoiceDto("AT-001", "Familie Berger", JAN, JUL,
                    1800, 600, 6 * 450, 1800 * 25, 600 * 8, 2700 + 45000 - 4800));
        }

        @Test
        void verify_invoice_is_saved() {
            when(meters.findById("AT-001")).thenReturn(Optional.of(METER));

            service.bill(request(JAN, 10_000, 500, JUL, 11_800, 1_100));

            verify(invoices).save(saved.capture());
            assertThat(saved.getValue()).isEqualTo(new Invoice("AT-001", JAN, JUL, 1800, 600, 42900));
        }

        @Test
        void verify_feed_in_cannot_make_total_negative() {
            when(meters.findById("AT-001")).thenReturn(Optional.of(METER));

            InvoiceDto invoice = service.bill(request(JAN, 1_000, 0, JUL, 1_100, 1_000));

            assertThat(invoice.feedInCreditCents()).isEqualTo(2500);
            assertThat(invoice.totalCents()).isEqualTo(invoice.baseFeeCents());
        }

        @Test
        void verify_no_consumption() {
            when(meters.findById("AT-001")).thenReturn(Optional.of(METER));

            InvoiceDto invoice = service.bill(request(JAN, 1_000, 0, JAN.plusDays(1), 1_000, 0));

            assertThat(invoice.totalCents()).isEqualTo(450);
        }

        @Test
        void verify_unknown_meter() {
            when(meters.findById("AT-001")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.bill(request(JAN, 0, 0, JUL, 10, 0)))
                    .isInstanceOf(MeterNotFoundException.class)
                    .hasMessageContaining("AT-001");
            verifyNoInteractions(invoices);
        }

        @Test
        void verify_meter_runs_backwards() {
            when(meters.findById("AT-001")).thenReturn(Optional.of(METER));

            assertThatThrownBy(() -> service.bill(request(JAN, 10_000, 0, JUL, 9_999, 0)))
                    .isInstanceOf(MeterRunsBackwardsException.class)
                    .hasMessageContaining("consumption");
            assertThatThrownBy(() -> service.bill(request(JAN, 10_000, 500, JUL, 10_100, 400)))
                    .isInstanceOf(MeterRunsBackwardsException.class)
                    .hasMessageContaining("feed-in");
            verify(invoices, never()).save(any());
        }

        @Test
        void verify_end_must_be_after_start() {
            when(meters.findById("AT-001")).thenReturn(Optional.of(METER));

            assertThatThrownBy(() -> service.bill(request(JUL, 0, 0, JUL, 10, 0)))
                    .isInstanceOf(InvalidPeriodException.class);
            assertThatThrownBy(() -> service.bill(request(JUL, 0, 0, JAN, 10, 0)))
                    .isInstanceOf(InvalidPeriodException.class);
            verify(invoices, never()).save(any());
        }
    }

    @Nested
    class InvoicesFor {

        @Test
        void verify_sorted_oldest_first() {
            when(meters.findById("AT-001")).thenReturn(Optional.of(METER));
            when(invoices.findByMeterId("AT-001")).thenReturn(List.of(
                    new Invoice("AT-001", JUL, JUL.plusMonths(6), 900, 0, 25200),
                    new Invoice("AT-001", JAN, JUL, 1800, 600, 42900)));

            assertThat(service.invoicesFor("AT-001")).containsExactly(
                    new InvoiceSummaryDto(JAN, JUL, 42900),
                    new InvoiceSummaryDto(JUL, JUL.plusMonths(6), 25200));
        }

        @Test
        void verify_meter_without_invoices() {
            when(meters.findById("AT-001")).thenReturn(Optional.of(METER));
            when(invoices.findByMeterId("AT-001")).thenReturn(List.of());

            assertThat(service.invoicesFor("AT-001")).isEmpty();
        }

        @Test
        void verify_unknown_meter() {
            when(meters.findById("XX")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.invoicesFor("XX")).isInstanceOf(MeterNotFoundException.class);
        }
    }
}
