package restfulapi.presentation;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import restfulapi.service.ConcertCreateCmd;
import restfulapi.service.ConcertService;
import restfulapi.service.ConcertView;
import restfulapi.service.TicketOrderCmd;
import restfulapi.service.TicketView;

import java.util.List;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/concerts")
public class ConcertController {

    private final ConcertService concertService;

    public ConcertController(ConcertService concertService) {
        this.concertService = concertService;
    }

    @GetMapping
    public List<ConcertView> findAll(@RequestParam(required = false) String artist) {
        return concertService.findAll(artist);
    }

    @GetMapping("/{reference}")
    public ResponseEntity<ConcertView> findByReference(@PathVariable UUID reference) {
        return concertService.findByReference(reference)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ConcertView> create(@Valid @RequestBody ConcertCreateCmd concert) {
        ConcertView created = concertService.create(concert);
        return ResponseEntity
                .created(linkTo(methodOn(ConcertController.class).findByReference(created.reference())).toUri())
                .body(created);
    }

    @PutMapping("/{reference}")
    public ConcertView replace(@PathVariable UUID reference, @Valid @RequestBody ConcertCreateCmd concert) {
        return concertService.replace(reference, concert);
    }

    @DeleteMapping("/{reference}")
    public ResponseEntity<Void> delete(@PathVariable UUID reference) {
        concertService.delete(reference);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{reference}/tickets")
    public List<TicketView> tickets(@PathVariable UUID reference) {
        return concertService.tickets(reference);
    }

    @PostMapping("/{reference}/tickets")
    public ResponseEntity<List<TicketView>> order(@PathVariable UUID reference, @Valid @RequestBody TicketOrderCmd order) {
        List<TicketView> tickets = concertService.order(reference, order);
        return ResponseEntity
                .created(linkTo(methodOn(ConcertController.class).tickets(reference)).toUri())
                .body(tickets);
    }

    @DeleteMapping("/{reference}/tickets/{ticketNumber}")
    public ResponseEntity<Void> cancelTicket(@PathVariable UUID reference, @PathVariable String ticketNumber) {
        concertService.cancelTicket(reference, ticketNumber);
        return ResponseEntity.noContent().build();
    }
}
