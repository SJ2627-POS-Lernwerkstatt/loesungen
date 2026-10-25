package restfulapi.presentation;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import restfulapi.service.BikeService;
import restfulapi.service.BikeView;
import restfulapi.service.RentalCreateCmd;
import restfulapi.service.RentalView;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/bikes")
public class BikeController {

    private final BikeService bikeService;

    public BikeController(BikeService bikeService) {
        this.bikeService = bikeService;
    }

    /** Links of one bike: self, its rentals and – if it stands somewhere – its station. */
    static EntityModel<BikeView> toModel(BikeView bike) {
        List<Link> links = new ArrayList<>();
        links.add(linkTo(methodOn(BikeController.class).findBike(bike.inventoryNumber())).withSelfRel());
        links.add(linkTo(methodOn(BikeController.class).rentals(bike.inventoryNumber())).withRel("rentals"));
        if (bike.stationId() != null) {
            links.add(linkTo(methodOn(StationController.class).findStation(bike.stationId())).withRel("station"));
        }
        return EntityModel.of(bike, links);
    }

    @GetMapping
    public PagedModel<EntityModel<BikeView>> findBikes(
            @PageableDefault(size = 10, sort = "inventoryNumber", direction = Sort.Direction.ASC) Pageable pageable,
            PagedResourcesAssembler<BikeView> assembler) {
        return assembler.toModel(bikeService.findBikes(pageable), BikeController::toModel);
    }

    @GetMapping("/{inventoryNumber}")
    public ResponseEntity<EntityModel<BikeView>> findBike(@PathVariable String inventoryNumber) {
        return bikeService.findBike(inventoryNumber)
                .map(BikeController::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{inventoryNumber}/rentals")
    public CollectionModel<RentalView> rentals(@PathVariable String inventoryNumber) {
        return CollectionModel.of(bikeService.rentals(inventoryNumber),
                linkTo(methodOn(BikeController.class).rentals(inventoryNumber)).withSelfRel(),
                linkTo(methodOn(BikeController.class).findBike(inventoryNumber)).withRel("bike"));
    }

    // ResponseEntity, not RentalView: methodOn(...) proxies the return type, and records are final.
    @GetMapping("/{inventoryNumber}/rentals/{rentalId}")
    public ResponseEntity<RentalView> rental(@PathVariable String inventoryNumber, @PathVariable long rentalId) {
        return ResponseEntity.ok(bikeService.rental(inventoryNumber, rentalId));
    }

    @PostMapping("/{inventoryNumber}/rentals")
    public ResponseEntity<RentalView> rent(@PathVariable String inventoryNumber, @Valid @RequestBody RentalCreateCmd rental) {
        RentalView created = bikeService.rent(inventoryNumber, rental);
        return ResponseEntity
                .created(linkTo(methodOn(BikeController.class).rental(inventoryNumber, created.id())).toUri())
                .body(created);
    }
}
