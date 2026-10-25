package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ormapping.model.ConferenceEvent;

import java.util.List;

public interface ConferenceEventRepository extends JpaRepository<ConferenceEvent, Long> {

    @Query("""
            select new ormapping.persistence.EventOverview(
                e.format, e.title, concat(e.room.building, '.', e.room.floor, '.', e.room.roomNo), e.room.seats)
            from ConferenceEvent e
            order by e.title""")
    List<EventOverview> findOverview();

    List<ConferenceEvent> findByRoomFloor(String floor);

    @Query("""
            select new ormapping.persistence.AttendeeCount(e.title, count(distinct a))
            from ConferenceEvent e left join e.timeSlots s left join s.attendees a
            group by e.id, e.title
            order by e.title""")
    List<AttendeeCount> findAttendeeCounts();
}
