package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ormapping.model.Booking;
import ormapping.model.BookingCode;
import ormapping.model.Room;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Polymorphic: returns private and company bookings, each as its own subclass. */
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByCode(BookingCode code);

    List<Booking> findByRoomAndDayOrderByStartTimeAsc(Room room, LocalDate day);

    /** Company bookings between both days, both included. */
    @Query("select count(b) from Booking b where type(b) = CompanyBooking and b.day between :from and :to")
    long countCompanyBookings(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
