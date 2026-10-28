package restfulapi.presentation;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import restfulapi.service.CampService;
import restfulapi.service.RegistrationUpdateCmd;
import restfulapi.service.RegistrationView;

@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final CampService campService;

    public RegistrationController(CampService campService) {
        this.campService = campService;
    }

    // ResponseEntity, not RegistrationView: methodOn(...) proxies the return type, and records are final.
    @GetMapping("/{id}")
    public ResponseEntity<RegistrationView> registration(@PathVariable long id) {
        return ResponseEntity.ok(campService.registration(id));
    }

    @PatchMapping("/{id}")
    public RegistrationView update(@PathVariable long id, @Valid @RequestBody RegistrationUpdateCmd update) {
        return campService.update(id, update);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable long id) {
        campService.cancel(id);
        return ResponseEntity.noContent().build();
    }
}
