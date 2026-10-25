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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ConcertController.class)
class ConcertControllerTest {

    private static final UUID REF = UUID.fromString("1198e346-551a-486a-868c-c7c17f33da38");
    private static final LocalDateTime START = LocalDateTime.of(2030, 5, 17, 20, 0);
    private static final ConcertView WANDA = new ConcertView(REF, "Wanda", "Gasometer", START, 4900, 3000, 120);
    private static final ConcertCreateCmd CREATE = new ConcertCreateCmd("Wanda", "Gasometer", START, 4900, 3000);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ConcertService concertService;

    @Nested
    class Read {

        @Test
        void verify_find_all() throws Exception {
            when(concertService.findAll(null)).thenReturn(List.of(WANDA));

            mockMvc.perform(get("/api/concerts"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].reference").value(REF.toString()))
                    .andExpect(jsonPath("$[0].ticket-price").value(4900))
                    .andExpect(jsonPath("$[0].tickets-sold").value(120))
                    .andExpect(jsonPath("$[0].start").value("2030-05-17T20:00:00"));
        }

        @Test
        void verify_find_all_by_artist_empty() throws Exception {
            when(concertService.findAll("Bilderbuch")).thenReturn(List.of());

            mockMvc.perform(get("/api/concerts").param("artist", "Bilderbuch"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        void verify_find_one() throws Exception {
            when(concertService.findByReference(REF)).thenReturn(Optional.of(WANDA));

            mockMvc.perform(get("/api/concerts/{reference}", REF))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.artist").value("Wanda"));
        }

        @Test
        void verify_find_one_not_found() throws Exception {
            when(concertService.findByReference(REF)).thenReturn(Optional.empty());

            mockMvc.perform(get("/api/concerts/{reference}", REF))
                    .andExpect(status().isNotFound());
        }

        @Test
        void verify_invalid_reference() throws Exception {
            mockMvc.perform(get("/api/concerts/not-a-uuid"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400));
            verifyNoInteractions(concertService);
        }
    }

    @Nested
    class Write {

        @Test
        void verify_create() throws Exception {
            when(concertService.create(CREATE)).thenReturn(WANDA);

            mockMvc.perform(post("/api/concerts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(CREATE)))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", endsWith("/api/concerts/" + REF)))
                    .andExpect(jsonPath("$.reference").value(REF.toString()));
        }

        @Test
        void verify_create_invalid() throws Exception {
            mockMvc.perform(post("/api/concerts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"artist": "", "venue": "Gasometer", "start": "2020-01-01T20:00:00",
                                     "ticket-price": -1, "capacity": 3000}"""))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", containsString("artist")))
                    .andExpect(jsonPath("$.detail", containsString("start")))
                    .andExpect(jsonPath("$.detail", containsString("ticketPrice")))
                    .andExpect(jsonPath("$.reference").isNotEmpty());
            verifyNoInteractions(concertService);
        }

        @Test
        void verify_create_missing_price() throws Exception {
            mockMvc.perform(post("/api/concerts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"artist": "Wanda", "venue": "Gasometer", "start": "2030-05-17T20:00:00", "capacity": 3000}"""))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", containsString("ticketPrice")));
        }

        @Test
        void verify_create_broken_json() throws Exception {
            mockMvc.perform(post("/api/concerts").contentType(MediaType.APPLICATION_JSON).content("{\"artist\":"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.title").value("Bad Request"));
        }

        @Test
        void verify_replace() throws Exception {
            when(concertService.replace(REF, CREATE)).thenReturn(WANDA);

            mockMvc.perform(put("/api/concerts/{reference}", REF)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(CREATE)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.venue").value("Gasometer"));
        }

        @Test
        void verify_replace_not_found() throws Exception {
            when(concertService.replace(REF, CREATE)).thenThrow(new ConcertNotFoundException(REF));

            mockMvc.perform(put("/api/concerts/{reference}", REF)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(CREATE)))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.reference").isNotEmpty());
        }

        @Test
        void verify_delete() throws Exception {
            mockMvc.perform(delete("/api/concerts/{reference}", REF))
                    .andExpect(status().isNoContent());
            verify(concertService).delete(REF);
        }

        @Test
        void verify_delete_with_tickets() throws Exception {
            doThrow(new ConcertHasTicketsException(REF)).when(concertService).delete(REF);

            mockMvc.perform(delete("/api/concerts/{reference}", REF))
                    .andExpect(status().isConflict());
        }
    }

    @Nested
    class Tickets {

        private final TicketOrderCmd order = new TicketOrderCmd("Lena Berger", "VIP", 2);

        @Test
        void verify_tickets() throws Exception {
            when(concertService.tickets(REF)).thenReturn(List.of(new TicketView("T-0001", "Lena Berger", "VIP")));

            mockMvc.perform(get("/api/concerts/{reference}/tickets", REF))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].ticket-number").value("T-0001"));
        }

        @Test
        void verify_tickets_of_unknown_concert() throws Exception {
            when(concertService.tickets(REF)).thenThrow(new ConcertNotFoundException(REF));

            mockMvc.perform(get("/api/concerts/{reference}/tickets", REF))
                    .andExpect(status().isNotFound());
        }

        @Test
        void verify_order() throws Exception {
            when(concertService.order(REF, order)).thenReturn(List.of(
                    new TicketView("T-0001", "Lena Berger", "VIP"), new TicketView("T-0002", "Lena Berger", "VIP")));

            mockMvc.perform(post("/api/concerts/{reference}/tickets", REF)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(order)))
                    .andExpect(status().isCreated())
                    .andExpect(header().string("Location", endsWith("/api/concerts/" + REF + "/tickets")))
                    .andExpect(jsonPath("$", hasSize(2)));
        }

        @Test
        void verify_order_sold_out() throws Exception {
            when(concertService.order(eq(REF), any())).thenThrow(new SoldOutException(2, 1));

            mockMvc.perform(post("/api/concerts/{reference}/tickets", REF)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(order)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.detail").value("requested 2 tickets, only 1 left"));
        }

        @Test
        void verify_order_invalid() throws Exception {
            mockMvc.perform(post("/api/concerts/{reference}/tickets", REF)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(new TicketOrderCmd("Lena", "BALCONY", 7))))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", containsString("category")))
                    .andExpect(jsonPath("$.detail", containsString("quantity")));
            verifyNoInteractions(concertService);
        }

        @Test
        void verify_cancel_ticket() throws Exception {
            mockMvc.perform(delete("/api/concerts/{reference}/tickets/{number}", REF, "T-0001"))
                    .andExpect(status().isNoContent());
            verify(concertService).cancelTicket(REF, "T-0001");
        }

        @Test
        void verify_cancel_unknown_ticket() throws Exception {
            doThrow(new TicketNotFoundException("T-9999")).when(concertService).cancelTicket(REF, "T-9999");

            mockMvc.perform(delete("/api/concerts/{reference}/tickets/{number}", REF, "T-9999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value("no ticket T-9999"));
        }
    }

    @Test
    void verify_unexpected_error() throws Exception {
        when(concertService.findAll(null)).thenThrow(new IllegalStateException("boom"));

        mockMvc.perform(get("/api/concerts"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("unexpected error"))
                .andExpect(jsonPath("$.reference").isNotEmpty());
    }
}
