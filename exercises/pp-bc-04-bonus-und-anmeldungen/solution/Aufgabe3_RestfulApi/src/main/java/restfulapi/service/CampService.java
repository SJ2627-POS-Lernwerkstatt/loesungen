package restfulapi.service;

import org.springframework.stereotype.Service;

import java.util.List;

/** Stub: the controller tests replace it with a mock. */
@Service
public class CampService {

    public CampView camp(String campId) {
        throw new CampNotFoundException(campId);
    }

    public List<RegistrationView> registrations(String campId) {
        throw new CampNotFoundException(campId);
    }

    public RegistrationView register(String campId, RegistrationCreateCmd registration) {
        throw new CampNotFoundException(campId);
    }

    public RegistrationView registration(long id) {
        throw new RegistrationNotFoundException(id);
    }

    public RegistrationView update(long id, RegistrationUpdateCmd update) {
        throw new RegistrationNotFoundException(id);
    }

    public void cancel(long id) {
        throw new RegistrationNotFoundException(id);
    }
}
