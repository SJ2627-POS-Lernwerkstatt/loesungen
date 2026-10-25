package restfulapi.presentation;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import restfulapi.service.BikeService;
import restfulapi.service.BikeView;
import restfulapi.service.StationView;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/stations")
public class StationController {

    private final BikeService bikeService;

    public StationController(BikeService bikeService) {
        this.bikeService = bikeService;
    }

    private static EntityModel<StationView> toModel(StationView station) {
        return EntityModel.of(station,
                linkTo(methodOn(StationController.class).findStation(station.id())).withSelfRel(),
                linkTo(methodOn(StationController.class).bikes(station.id(), null, null)).withRel("bikes"));
    }

    @GetMapping
    public CollectionModel<EntityModel<StationView>> findStations() {
        List<EntityModel<StationView>> stations = bikeService.findStations().stream().map(StationController::toModel).toList();
        return CollectionModel.of(stations, linkTo(methodOn(StationController.class).findStations()).withSelfRel());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<StationView>> findStation(@PathVariable long id) {
        return bikeService.findStation(id)
                .map(StationController::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/bikes")
    public PagedModel<EntityModel<BikeView>> bikes(@PathVariable long id,
                                                   @PageableDefault(size = 10) Pageable pageable,
                                                   PagedResourcesAssembler<BikeView> assembler) {
        return assembler.toModel(bikeService.bikesAt(id, pageable), BikeController::toModel);
    }
}
