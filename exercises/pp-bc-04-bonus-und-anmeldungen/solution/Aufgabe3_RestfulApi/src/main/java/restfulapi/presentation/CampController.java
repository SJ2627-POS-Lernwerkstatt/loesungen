package restfulapi.presentation;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import restfulapi.service.CampService;
import restfulapi.service.CampView;
import restfulapi.service.RegistrationCreateCmd;
import restfulapi.service.RegistrationView;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/camps")
public class CampController {

    private final CampService campService;

    public CampController(CampService campService) {
        this.campService = campService;
    }

    @GetMapping("/{campId}")
    public CampView camp(@PathVariable String campId) {
        return campService.camp(campId);
    }

    @GetMapping("/{campId}/registrations")
    public List<RegistrationView> registrations(@PathVariable String campId) {
        return campService.registrations(campId);
    }

    @PostMapping("/{campId}/registrations")
    public ResponseEntity<RegistrationView> register(@PathVariable String campId,
                                                     @Valid @RequestBody RegistrationCreateCmd registration) {
        RegistrationView created = campService.register(campId, registration);
        return ResponseEntity
                .created(linkTo(methodOn(RegistrationController.class).registration(created.id())).toUri())
                .body(created);
    }
}
