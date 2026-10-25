package businessservice.service;

import businessservice.model.Reservation;
import businessservice.model.Screening;
import businessservice.persistence.ReservationRepository;
import businessservice.persistence.ScreeningRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 11, 20, 20, 0);
    private static final Screening DUNE = new Screening(7, "Dune: Part Three", "Saal 2", START, 10);
    private static final LocalDateTime EARLY = START.minusDays(1);

    @Mock
    private ScreeningRepository screenings;

    @Mock
    private ReservationRepository reservations;

    @InjectMocks
    private ReservationService service;

    @Captor
    private ArgumentCaptor<Reservation> saved;

    private static Reservation existing(long id, int seats) {
        return new Reservation(id, 7, "Kunde " + id, seats, EARLY.minusDays(1));
    }

    @Nested
    class Reserve {

        @BeforeEach
        void screening() {
            when(screenings.findById(7)).thenReturn(Optional.of(DUNE));
        }

        @Test
        void verify_reservation_is_saved_and_mapped() {
            when(reservations.findByScreeningId(7)).thenReturn(List.of(existing(1, 4)));
            when(reservations.save(any())).thenAnswer(call -> call.<Reservation>getArgument(0).withId(42));

            ReservationDto dto = service.reserve(7, "  Lena Berger ", 6, EARLY);

            assertThat(dto).isEqualTo(new ReservationDto(42, "Dune: Part Three", "Saal 2", START, "Lena Berger", 6));
            verify(reservations).save(saved.capture());
            assertThat(saved.getValue().id()).isNull();
            assertThat(saved.getValue().createdAt()).isEqualTo(EARLY);
        }

        @Test
        void verify_not_enough_seats() {
            when(reservations.findByScreeningId(7)).thenReturn(List.of(existing(1, 4), existing(2, 3)));

            assertThatThrownBy(() -> service.reserve(7, "Lena", 4, EARLY))
                    .isInstanceOf(NotEnoughSeatsException.class)
                    .hasMessage("requested 4 seats, only 3 free");
            verify(reservations, never()).save(any());
        }

        @Test
        void verify_last_free_seats() {
            when(reservations.findByScreeningId(7)).thenReturn(List.of(existing(1, 4), existing(2, 3)));
            when(reservations.save(any())).thenAnswer(call -> call.<Reservation>getArgument(0).withId(3));

            assertThat(service.reserve(7, "Lena", 3, EARLY).seats()).isEqualTo(3);
        }

        @Test
        void verify_closed_30_minutes_before_start() {
            assertThatThrownBy(() -> service.reserve(7, "Lena", 1, START.minusMinutes(30)))
                    .isInstanceOf(ReservationClosedException.class);
        }

        @Test
        void verify_open_until_31_minutes_before_start() {
            when(reservations.findByScreeningId(7)).thenReturn(List.of());
            when(reservations.save(any())).thenAnswer(call -> call.<Reservation>getArgument(0).withId(1));

            assertThat(service.reserve(7, "Lena", 1, START.minusMinutes(31)).id()).isEqualTo(1);
        }
    }

    @ParameterizedTest(name = "{0} Plätze")
    @ValueSource(ints = {0, -1, 9})
    void verify_invalid_number_of_seats(int seats) {
        assertThatThrownBy(() -> service.reserve(7, "Lena", seats, EARLY)).isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(screenings, reservations);
    }

    @Test
    void verify_customer_required() {
        assertThatThrownBy(() -> service.reserve(7, " ", 2, EARLY)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void verify_unknown_screening() {
        when(screenings.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.availability(99))
                .isInstanceOf(ScreeningNotFoundException.class)
                .hasMessage("no screening with id 99");
    }

    @Test
    void verify_availability() {
        when(screenings.findById(7)).thenReturn(Optional.of(DUNE));
        when(reservations.findByScreeningId(7)).thenReturn(List.of(existing(1, 4), existing(2, 3)));

        assertThat(service.availability(7)).isEqualTo(new AvailabilityDto(7, "Dune: Part Three", 10, 7, 3));
    }

    @Test
    void verify_cancel() {
        Reservation reservation = existing(5, 2);
        when(reservations.findById(5)).thenReturn(Optional.of(reservation));
        when(screenings.findById(7)).thenReturn(Optional.of(DUNE));

        service.cancel(5, START.minusHours(2).minusMinutes(1));

        verify(reservations).delete(reservation);
    }

    @Test
    void verify_cancel_too_late() {
        when(reservations.findById(5)).thenReturn(Optional.of(existing(5, 2)));
        when(screenings.findById(7)).thenReturn(Optional.of(DUNE));

        assertThatThrownBy(() -> service.cancel(5, START.minusHours(2))).isInstanceOf(ReservationClosedException.class);
        verify(reservations, never()).delete(any());
    }

    @Test
    void verify_cancel_unknown_reservation() {
        when(reservations.findById(5)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cancel(5, EARLY)).isInstanceOf(ReservationNotFoundException.class);
    }
}
