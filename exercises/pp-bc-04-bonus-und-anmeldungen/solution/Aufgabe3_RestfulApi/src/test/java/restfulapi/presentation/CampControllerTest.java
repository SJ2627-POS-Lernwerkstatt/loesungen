package restfulapi.presentation;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import restfulapi.service.*;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({CampController.class, RegistrationController.class})
class CampControllerTest {

    private static final CampView SUMMER = new CampView("SOMMER-26-1", "Abenteuercamp Ossiacher See",
            LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 18), 8, 12, 40, 39);
    private static final RegistrationView MIA = RegistrationJsonTest.MIA;
    private static final RegistrationCreateCmd CREATE = new RegistrationCreateCmd(MIA.child(), MIA.guardian(), "Vegetarisch");
    private static final String VALID_BODY = """
            {
              "child": { "first-name": "Mia", "last-name": "Berger", "birth-date": "2016-04-12" },
              "guardian": { "name": "Lena Berger", "email": "lena.berger@example.com", "phone": "+43 664 1234567" },
              "notes": "Vegetarisch"
            }""";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CampService campService;

    @Nested
    class Camps {

        @Test
        void verify_camp() throws Exception {
            when(campService.camp("SOMMER-26-1")).thenReturn(SUMMER);

            mockMvc.perform(get("/api/camps/SOMMER-26-1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.min-age").value(8))
                    .andExpect(jsonPath("$.registered").value(39));
        }

        @Test
        void verify_unknown_camp() throws Exception {
            when(campService.camp("WINTER")).thenThrow(new CampNotFoundException("WINTER"));

            mockMvc.perform(get("/api/camps/WINTER"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("no camp WINTER"))
                    .andExpect(jsonPath("$.reference", notNullValue()));
        }

        @Test
        void verify_registrations() throws Exception {
            when(campService.registrations("SOMMER-26-1")).thenReturn(List.of(MIA));

            mockMvc.perform(get("/api/camps/SOMMER-26-1/registrations"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].child.first-name").value("Mia"));
        }

        @Test
        void verify_no_registrations() throws Exception {
            when(campService.registrations("SOMMER-26-1")).thenReturn(List.of());

            mockMvc.perform(get("/api/camps/SOMMER-26-1/registrations"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    @Nested
    class Register {

        @Test
        void verify_register() throws Exception {
            when(campService.register("SOMMER-26-1", CREATE)).thenReturn(MIA);

            mockMvc.perform(post("/api/camps/SOMMER-26-1/registrations")
                            .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", endsWith("/api/registrations/17")))
                    .andExpect(jsonPath("$.camp-id").value("SOMMER-26-1"));
        }

        @Test
        void verify_register_without_notes() throws Exception {
            RegistrationCreateCmd withoutNotes = new RegistrationCreateCmd(MIA.child(), MIA.guardian(), null);
            when(campService.register("SOMMER-26-1", withoutNotes)).thenReturn(MIA);

            mockMvc.perform(post("/api/camps/SOMMER-26-1/registrations")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(withoutNotes)))
                    .andExpect(status().isCreated());
        }

        @Test
        void verify_nested_fields_are_validated() throws Exception {
            mockMvc.perform(post("/api/camps/SOMMER-26-1/registrations")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "child": { "first-name": "", "last-name": "Berger", "birth-date": "2099-01-01" },
                                      "guardian": { "name": "Lena Berger", "email": "keine-mail", "phone": "abc" }
                                    }"""))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", containsString("child.firstName")))
                    .andExpect(jsonPath("$.detail", containsString("child.birthDate")))
                    .andExpect(jsonPath("$.detail", containsString("guardian.email")))
                    .andExpect(jsonPath("$.detail", containsString("guardian.phone")))
                    .andExpect(jsonPath("$.detail", not(containsString("lastName"))));
            verifyNoInteractions(campService);
        }

        @Test
        void verify_missing_nested_objects() throws Exception {
            mockMvc.perform(post("/api/camps/SOMMER-26-1/registrations")
                            .contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", containsString("child")))
                    .andExpect(jsonPath("$.detail", containsString("guardian")));
            verifyNoInteractions(campService);
        }

        @Test
        void verify_camp_full() throws Exception {
            when(campService.register(eq("SOMMER-26-1"), any())).thenThrow(new CampFullException("SOMMER-26-1", 40));

            mockMvc.perform(post("/api/camps/SOMMER-26-1/registrations")
                            .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.detail").value("camp SOMMER-26-1 is full (40 places)"));
        }

        @Test
        void verify_age_not_allowed() throws Exception {
            when(campService.register(eq("SOMMER-26-1"), any()))
                    .thenThrow(new AgeNotAllowedException("SOMMER-26-1", 13, 8, 12));

            mockMvc.perform(post("/api/camps/SOMMER-26-1/registrations")
                            .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.reference", notNullValue()));
        }

        @Test
        void verify_already_registered() throws Exception {
            when(campService.register(eq("SOMMER-26-1"), any()))
                    .thenThrow(new AlreadyRegisteredException("SOMMER-26-1", "Mia Berger"));

            mockMvc.perform(post("/api/camps/SOMMER-26-1/registrations")
                            .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                    .andExpect(status().isConflict());
        }

        @Test
        void verify_register_for_unknown_camp() throws Exception {
            when(campService.register(eq("WINTER"), any())).thenThrow(new CampNotFoundException("WINTER"));

            mockMvc.perform(post("/api/camps/WINTER/registrations")
                            .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    class Registrations {

        @Test
        void verify_registration() throws Exception {
            when(campService.registration(17)).thenReturn(MIA);

            mockMvc.perform(get("/api/registrations/17"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.guardian.phone").value("+43 664 1234567"))
                    .andExpect(jsonPath("$.registered-at").value("2026-10-20T18:30:00"));
        }

        @Test
        void verify_unknown_registration() throws Exception {
            when(campService.registration(99)).thenThrow(new RegistrationNotFoundException(99));

            mockMvc.perform(get("/api/registrations/99"))
                    .andExpect(status().isNotFound());
        }

        @Test
        void verify_patch_changes_only_given_fields() throws Exception {
            RegistrationUpdateCmd update = new RegistrationUpdateCmd(null, "+43 660 7654321", null);
            when(campService.update(17, update)).thenReturn(MIA);

            mockMvc.perform(patch("/api/registrations/17")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"guardian-phone": "+43 660 7654321"}"""))
                    .andExpect(status().isOk());
            verify(campService).update(17, update);
        }

        @Test
        void verify_patch_invalid() throws Exception {
            mockMvc.perform(patch("/api/registrations/17")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"guardian-email": "keine-mail", "guardian-phone": "12"}"""))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", containsString("guardianEmail")))
                    .andExpect(jsonPath("$.detail", containsString("guardianPhone")));
            verifyNoInteractions(campService);
        }

        @Test
        void verify_cancel() throws Exception {
            mockMvc.perform(delete("/api/registrations/17"))
                    .andExpect(status().isNoContent());
            verify(campService).cancel(17);
        }

        @Test
        void verify_cancel_too_late() throws Exception {
            doThrow(new TooLateToCancelException(17, LocalDate.of(2027, 7, 12))).when(campService).cancel(17);

            mockMvc.perform(delete("/api/registrations/17"))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.detail", containsString("2027-07-12")));
        }
    }
}
