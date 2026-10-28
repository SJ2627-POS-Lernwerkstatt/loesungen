package restfulapi.presentation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import restfulapi.service.DailyStatisticsView;
import restfulapi.service.MeasurementCreateCmd;
import restfulapi.service.MeasurementView;
import restfulapi.service.SensorService;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.format.annotation.DateTimeFormat.ISO;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

// No @Validated: Spring MVC validates @Min/@Max on parameters itself and answers 400.
@RestController
@RequestMapping("/api/sensors/{sensorId}")
public class SensorController {

    static final Duration MAX_RANGE = Duration.ofDays(31);

    private final SensorService sensorService;

    public SensorController(SensorService sensorService) {
        this.sensorService = sensorService;
    }

    @GetMapping("/measurements")
    public List<MeasurementView> measurements(@PathVariable String sensorId,
            @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE_TIME) LocalDateTime to) {
        if (from != null && to != null) {
            if (to.isBefore(from)) {
                throw new InvalidRangeException("to " + to + " is before from " + from);
            }
            if (Duration.between(from, to).compareTo(MAX_RANGE) > 0) {
                throw new InvalidRangeException("range from " + from + " to " + to + " is longer than 31 days");
            }
        }
        return sensorService.measurements(sensorId, from, to);
    }

    @GetMapping("/measurements/latest")
    public List<MeasurementView> latest(@PathVariable String sensorId,
                                        @RequestParam(defaultValue = "10") @Min(1) @Max(100) int count) {
        return sensorService.latest(sensorId, count);
    }

    @GetMapping("/measurements/{id}")
    public ResponseEntity<MeasurementView> measurement(@PathVariable String sensorId, @PathVariable long id) {
        return ResponseEntity.ok(sensorService.measurement(sensorId, id));
    }

    @PostMapping("/measurements")
    public ResponseEntity<MeasurementView> add(@PathVariable String sensorId,
                                               @Valid @RequestBody MeasurementCreateCmd measurement) {
        MeasurementView created = sensorService.add(sensorId, measurement);
        return ResponseEntity
                .created(linkTo(methodOn(SensorController.class).measurement(sensorId, created.id())).toUri())
                .body(created);
    }

    /** 204 if the sensor has no measurements that day. */
    @GetMapping("/statistics")
    public ResponseEntity<DailyStatisticsView> statistics(@PathVariable String sensorId,
            @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate date) {
        return sensorService.statistics(sensorId, date)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }
}
