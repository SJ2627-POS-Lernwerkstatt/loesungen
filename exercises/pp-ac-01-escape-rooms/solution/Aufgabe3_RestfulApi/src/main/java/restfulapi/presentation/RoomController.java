package restfulapi.presentation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import restfulapi.service.BookingView;
import restfulapi.service.RoomCmd;
import restfulapi.service.RoomService;
import restfulapi.service.RoomView;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    // Constraints on a parameter are checked by Spring's built-in method validation: ?players=0 -> 400.
    @GetMapping
    public List<RoomView> findAll(@RequestParam(required = false) @Min(1) @Max(10) Integer players) {
        return roomService.findAll(players);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomView> findById(@PathVariable long id) {
        return roomService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<RoomView> create(@Valid @RequestBody RoomCmd room) {
        RoomView created = roomService.create(room);
        return ResponseEntity
                .created(linkTo(methodOn(RoomController.class).findById(created.id())).toUri())
                .body(created);
    }

    @PutMapping("/{id}")
    public RoomView replace(@PathVariable long id, @Valid @RequestBody RoomCmd room) {
        return roomService.replace(id, room);
    }

    @GetMapping("/{id}/bookings")
    public List<BookingView> bookings(@PathVariable long id,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate day) {
        return roomService.bookings(id, day);
    }
}
