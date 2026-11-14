package restfulapi.presentation;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RoomController.class)
class RoomControllerTest {

    private static final LocalDate SATURDAY = LocalDate.of(2026, 12, 5);
    private static final RoomView PHARAOH = new RoomView(7, "Grab des Pharao", "Ägypten", "Wien Mitte", 2, 6, 60);
    private static final RoomView LAB = new RoomView(8, "Das Labor", "Science-Fiction", "Wien Mitte", 3, 5, 75);
    private static final RoomCmd CREATE_PHARAOH = new RoomCmd("Grab des Pharao", "Ägypten", "Wien Mitte", 2, 6, 60);
    private static final BookingView AFTERNOON = new BookingView("WIE-00002", SATURDAY, LocalTime.of(14, 0), 6,
            BookingType.COMPANY, "Datenwerk GmbH");
    private static final BookingView EVENING = new BookingView("WIE-00001", SATURDAY, LocalTime.of(18, 30), 4,
            BookingType.PRIVATE, "Lena Berger");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RoomService roomService;

    private String json(Object body) {
        return objectMapper.writeValueAsString(body);
    }

    @Nested
    class FindAll {

        @Test
        void verify_find_all() throws Exception {
            when(roomService.findAll(null)).thenReturn(List.of(LAB, PHARAOH));

            mockMvc.perform(get("/api/rooms"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].id").value(8))
                    .andExpect(jsonPath("$[0].name").value("Das Labor"))
                    .andExpect(jsonPath("$[1].min-players").value(2))
                    .andExpect(jsonPath("$[1].max-players").value(6))
                    .andExpect(jsonPath("$[1].time-limit").value(60))
                    .andExpect(jsonPath("$[1].venue").value("Wien Mitte"));
        }

        @Test
        void verify_find_all_empty() throws Exception {
            when(roomService.findAll(null)).thenReturn(List.of());

            mockMvc.perform(get("/api/rooms"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        void verify_filter_by_players() throws Exception {
            when(roomService.findAll(6)).thenReturn(List.of(PHARAOH));

            mockMvc.perform(get("/api/rooms").param("players", "6"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].name").value("Grab des Pharao"));
            verify(roomService).findAll(6);
        }

        @ParameterizedTest
        @ValueSource(strings = {"1", "10"})
        void verify_filter_limits_are_allowed(String players) throws Exception {
            when(roomService.findAll(any())).thenReturn(List.of());

            mockMvc.perform(get("/api/rooms").param("players", players))
                    .andExpect(status().isOk());
        }

        @ParameterizedTest
        @ValueSource(strings = {"0", "11", "viele"})
        void verify_invalid_filter_is_rejected(String players) throws Exception {
            mockMvc.perform(get("/api/rooms").param("players", players))
                    .andExpect(status().isBadRequest());
            verifyNoInteractions(roomService);
        }
    }

    @Nested
    class FindOne {

        @Test
        void verify_find_one() throws Exception {
            when(roomService.findById(7)).thenReturn(Optional.of(PHARAOH));

            mockMvc.perform(get("/api/rooms/7"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(7))
                    .andExpect(jsonPath("$.theme").value("Ägypten"));
        }

        @Test
        void verify_find_one_not_found() throws Exception {
            when(roomService.findById(99)).thenReturn(Optional.empty());

            mockMvc.perform(get("/api/rooms/99"))
                    .andExpect(status().isNotFound());
        }

        @Test
        void verify_id_must_be_a_number() throws Exception {
            mockMvc.perform(get("/api/rooms/pharao"))
                    .andExpect(status().isBadRequest());
            verifyNoInteractions(roomService);
        }
    }

    @Nested
    class Create {

        @Test
        void verify_create() throws Exception {
            when(roomService.create(CREATE_PHARAOH)).thenReturn(PHARAOH);

            mockMvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON).content(json(CREATE_PHARAOH)))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", endsWith("/api/rooms/7")))
                    .andExpect(jsonPath("$.id").value(7))
                    .andExpect(jsonPath("$.name").value("Grab des Pharao"));
            verify(roomService).create(CREATE_PHARAOH);
        }

        @Test
        void verify_create_reads_the_json_names() throws Exception {
            when(roomService.create(any())).thenReturn(PHARAOH);
            String body = """
                    { "name": "Grab des Pharao", "theme": "Ägypten", "venue": "Wien Mitte",
                      "min-players": 2, "max-players": 6, "time-limit": 60 }""";

            mockMvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isCreated());
            verify(roomService).create(CREATE_PHARAOH);
        }

        @Test
        void verify_create_at_the_limits() throws Exception {
            RoomCmd limits = new RoomCmd("A".repeat(60), "B".repeat(40), "Wien Mitte", 1, 10, 120);
            when(roomService.create(limits)).thenReturn(PHARAOH);

            mockMvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON).content(json(limits)))
                    .andExpect(status().isCreated());
        }

        @Test
        void verify_invalid_room_names_every_field() throws Exception {
            RoomCmd invalid = new RoomCmd(" ", "B".repeat(41), null, 0, 11, 29);

            mockMvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON).content(json(invalid)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", allOf(containsString("name"), containsString("theme"),
                            containsString("venue"), containsString("minPlayers"), containsString("maxPlayers"),
                            containsString("timeLimit"))))
                    .andExpect(jsonPath("$.reference", notNullValue()));
            verifyNoInteractions(roomService);
        }

        @Test
        void verify_missing_number_is_rejected() throws Exception {
            String body = """
                    { "name": "Grab des Pharao", "theme": "Ägypten", "venue": "Wien Mitte", "min-players": 2, "max-players": 6 }""";

            mockMvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", containsString("timeLimit")));
            verifyNoInteractions(roomService);
        }

        @Test
        void verify_create_conflict() throws Exception {
            when(roomService.create(CREATE_PHARAOH)).thenThrow(new RoomExistsException("Wien Mitte", "Grab des Pharao"));

            mockMvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON).content(json(CREATE_PHARAOH)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.detail").value("room Grab des Pharao already exists in Wien Mitte"))
                    .andExpect(jsonPath("$.reference", notNullValue()));
        }

        @Test
        void verify_no_json_is_rejected() throws Exception {
            mockMvc.perform(post("/api/rooms").contentType(MediaType.TEXT_PLAIN).content("Grab des Pharao"))
                    .andExpect(status().isUnsupportedMediaType());
            verifyNoInteractions(roomService);
        }
    }

    @Nested
    class Replace {

        @Test
        void verify_replace() throws Exception {
            RoomCmd longer = new RoomCmd("Grab des Pharao", "Ägypten", "Wien Mitte", 2, 6, 90);
            when(roomService.replace(7, longer)).thenReturn(new RoomView(7, "Grab des Pharao", "Ägypten", "Wien Mitte", 2, 6, 90));

            mockMvc.perform(put("/api/rooms/7").contentType(MediaType.APPLICATION_JSON).content(json(longer)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(7))
                    .andExpect(jsonPath("$.time-limit").value(90));
            verify(roomService).replace(7, longer);
        }

        @Test
        void verify_replace_not_found() throws Exception {
            when(roomService.replace(eq(99L), any())).thenThrow(new RoomNotFoundException(99));

            mockMvc.perform(put("/api/rooms/99").contentType(MediaType.APPLICATION_JSON).content(json(CREATE_PHARAOH)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("room not found: 99"))
                    .andExpect(jsonPath("$.reference", notNullValue()));
        }

        @Test
        void verify_replace_with_a_taken_name() throws Exception {
            when(roomService.replace(eq(8L), any())).thenThrow(new RoomExistsException("Wien Mitte", "Grab des Pharao"));

            mockMvc.perform(put("/api/rooms/8").contentType(MediaType.APPLICATION_JSON).content(json(CREATE_PHARAOH)))
                    .andExpect(status().isConflict());
        }

        @Test
        void verify_replace_is_validated() throws Exception {
            RoomCmd invalid = new RoomCmd("Grab des Pharao", "Ägypten", "Wien Mitte", 2, 6, 150);

            mockMvc.perform(put("/api/rooms/7").contentType(MediaType.APPLICATION_JSON).content(json(invalid)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", containsString("timeLimit")));
            verifyNoInteractions(roomService);
        }
    }

    @Nested
    class Bookings {

        @Test
        void verify_bookings_of_a_room() throws Exception {
            when(roomService.bookings(7, null)).thenReturn(List.of(AFTERNOON, EVENING));

            mockMvc.perform(get("/api/rooms/7/bookings"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].code").value("WIE-00002"))
                    .andExpect(jsonPath("$[0].day").value("2026-12-05"))
                    .andExpect(jsonPath("$[0].start").value("14:00:00"))
                    .andExpect(jsonPath("$[0].type").value("COMPANY"))
                    .andExpect(jsonPath("$[0].booked-by").value("Datenwerk GmbH"))
                    .andExpect(jsonPath("$[1].players").value(4));
        }

        @Test
        void verify_bookings_of_a_day() throws Exception {
            when(roomService.bookings(7, SATURDAY)).thenReturn(List.of(EVENING));

            mockMvc.perform(get("/api/rooms/7/bookings").param("day", "2026-12-05"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)));
            verify(roomService).bookings(7, SATURDAY);
        }

        @Test
        void verify_room_without_bookings() throws Exception {
            when(roomService.bookings(8, null)).thenReturn(List.of());

            mockMvc.perform(get("/api/rooms/8/bookings"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        void verify_bookings_of_an_unknown_room() throws Exception {
            when(roomService.bookings(eq(99L), any())).thenThrow(new RoomNotFoundException(99));

            mockMvc.perform(get("/api/rooms/99/bookings"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.reference", notNullValue()));
        }

        @Test
        void verify_invalid_day_is_rejected() throws Exception {
            mockMvc.perform(get("/api/rooms/7/bookings").param("day", "5.12.2026"))
                    .andExpect(status().isBadRequest());
            verify(roomService, never()).bookings(anyLong(), any());
        }
    }

    @Test
    void verify_unexpected_error_is_500_with_reference() throws Exception {
        when(roomService.findAll(null)).thenThrow(new IllegalStateException("database down"));

        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("unexpected error"))
                .andExpect(jsonPath("$.reference", notNullValue()));
    }
}
