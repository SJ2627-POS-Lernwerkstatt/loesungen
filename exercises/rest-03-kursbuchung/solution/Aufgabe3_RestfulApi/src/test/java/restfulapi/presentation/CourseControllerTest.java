package restfulapi.presentation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import restfulapi.service.*;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourseController.class)
class CourseControllerTest {

    private static final SessionDto MONDAY = new SessionDto(LocalDate.of(2026, 11, 23), LocalTime.of(18, 0), LocalTime.of(20, 0), "C.3.07");
    private static final CourseView JAVA = CourseJsonTest.JAVA;
    private static final CourseCreateCmd CREATE = new CourseCreateCmd("IT-101", "Java für Einsteiger", Category.IT, 12, List.of(MONDAY));
    private static final ParticipantCmd LENA = new ParticipantCmd("Lena Berger", "lena@example.com");
    private static final ParticipantDto LENA_REGISTERED = new ParticipantDto("Lena Berger", "lena@example.com");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CourseService courseService;

    private String json(Object value) {
        return objectMapper.writeValueAsString(value);
    }

    @Test
    void verify_find_by_category() throws Exception {
        when(courseService.findAll(Category.IT)).thenReturn(List.of(JAVA));

        mockMvc.perform(get("/api/courses").param("category", "IT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("IT-101"))
                .andExpect(jsonPath("$[0].sessions[0].room").value("C.3.07"));
    }

    @Test
    void verify_unknown_category() throws Exception {
        mockMvc.perform(get("/api/courses").param("category", "COOKING"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(courseService);
    }

    @Test
    void verify_find_by_code_not_found() throws Exception {
        when(courseService.findByCode("IT-999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/courses/IT-999")).andExpect(status().isNotFound());
    }

    @Test
    void verify_create() throws Exception {
        when(courseService.create(CREATE)).thenReturn(JAVA);

        mockMvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content(json(CREATE)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/courses/IT-101"))
                .andExpect(jsonPath("$.max-participants").value(12));
    }

    @Test
    void verify_create_invalid_nested_session() throws Exception {
        mockMvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content("""
                        {"code": "IT-101", "title": "Java", "category": "IT", "max-participants": 12,
                         "sessions": [{"date": "2026-11-23", "from": "18:00", "to": "20:00", "room": ""}]}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("sessions[0].room must not be blank"));
        verifyNoInteractions(courseService);
    }

    @Test
    void verify_create_invalid_fields() throws Exception {
        mockMvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content("""
                        {"code": "it101", "title": "Java", "category": "IT", "max-participants": 40, "sessions": []}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("code")))
                .andExpect(jsonPath("$.detail", containsString("maxParticipants")))
                .andExpect(jsonPath("$.detail", containsString("sessions")));
    }

    @Test
    void verify_create_existing() throws Exception {
        when(courseService.create(any())).thenThrow(new CourseExistsException("IT-101"));

        mockMvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content(json(CREATE)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("course IT-101 already exists"));
    }

    @Test
    void verify_patch_only_capacity() throws Exception {
        when(courseService.update("IT-101", new CourseUpdateCmd(null, 15))).thenReturn(JAVA);

        mockMvc.perform(patch("/api/courses/IT-101").contentType(MediaType.APPLICATION_JSON).content("""
                        {"max-participants": 15}"""))
                .andExpect(status().isOk());
        verify(courseService).update("IT-101", new CourseUpdateCmd(null, 15));
    }

    @Test
    void verify_patch_capacity_too_small() throws Exception {
        when(courseService.update(eq("IT-101"), any())).thenThrow(new CapacityTooSmallException(2, 3));

        mockMvc.perform(patch("/api/courses/IT-101").contentType(MediaType.APPLICATION_JSON).content("""
                        {"max-participants": 2}"""))
                .andExpect(status().isConflict());
    }

    @Test
    void verify_patch_invalid() throws Exception {
        mockMvc.perform(patch("/api/courses/IT-101").contentType(MediaType.APPLICATION_JSON).content("""
                        {"title": "", "max-participants": 1}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("title")))
                .andExpect(jsonPath("$.detail", containsString("maxParticipants")));
    }

    @Test
    void verify_delete() throws Exception {
        mockMvc.perform(delete("/api/courses/IT-101")).andExpect(status().isNoContent());
        verify(courseService).delete("IT-101");
    }

    @Test
    void verify_participants_empty() throws Exception {
        when(courseService.participants("IT-101")).thenReturn(List.of());

        mockMvc.perform(get("/api/courses/IT-101/participants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void verify_register() throws Exception {
        when(courseService.register("IT-101", LENA)).thenReturn(LENA_REGISTERED);

        mockMvc.perform(post("/api/courses/IT-101/participants").contentType(MediaType.APPLICATION_JSON).content(json(LENA)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/courses/IT-101/participants/lena@example.com"));
    }

    @Test
    void verify_register_full_and_twice() throws Exception {
        when(courseService.register("IT-101", LENA)).thenThrow(new CourseFullException("IT-101"));
        when(courseService.register("IT-102", LENA)).thenThrow(new AlreadyRegisteredException("lena@example.com"));

        mockMvc.perform(post("/api/courses/IT-101/participants").contentType(MediaType.APPLICATION_JSON).content(json(LENA)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("course IT-101 is full"));
        mockMvc.perform(post("/api/courses/IT-102/participants").contentType(MediaType.APPLICATION_JSON).content(json(LENA)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("lena@example.com is already registered"));
    }

    @Test
    void verify_register_at_unknown_course() throws Exception {
        when(courseService.register(eq("IT-999"), any())).thenThrow(new CourseNotFoundException("IT-999"));

        mockMvc.perform(post("/api/courses/IT-999/participants").contentType(MediaType.APPLICATION_JSON).content(json(LENA)))
                .andExpect(status().isNotFound());
    }

    @Test
    void verify_unregister_unknown() throws Exception {
        doThrow(new ParticipantNotFoundException("tom@example.com")).when(courseService).unregister("IT-101", "tom@example.com");

        mockMvc.perform(delete("/api/courses/IT-101/participants/tom@example.com"))
                .andExpect(status().isNotFound());
    }
}
