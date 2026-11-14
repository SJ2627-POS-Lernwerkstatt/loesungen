package restfulapi.service;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Stub: the controller tests replace it with a mock. */
@Service
public class RoomService {

    /** {@code players} is optional: {@code null} returns all rooms, otherwise the rooms a group of that size may play. */
    public List<RoomView> findAll(Integer players) {
        return List.of();
    }

    public Optional<RoomView> findById(long id) {
        return Optional.empty();
    }

    /** @throws RoomExistsException the venue already has a room with this name */
    public RoomView create(RoomCmd room) {
        throw new UnsupportedOperationException("stub");
    }

    /**
     * Replaces every field of the room.
     *
     * @throws RoomNotFoundException no room with this id
     * @throws RoomExistsException   another room of the venue already has the new name
     */
    public RoomView replace(long id, RoomCmd room) {
        throw new RoomNotFoundException(id);
    }

    /**
     * Bookings of the room sorted by day and start; {@code day} is optional.
     *
     * @throws RoomNotFoundException no room with this id
     */
    public List<BookingView> bookings(long id, LocalDate day) {
        throw new RoomNotFoundException(id);
    }
}
