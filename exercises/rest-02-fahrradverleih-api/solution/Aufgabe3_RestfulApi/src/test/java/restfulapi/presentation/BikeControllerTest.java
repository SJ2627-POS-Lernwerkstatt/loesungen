package restfulapi.presentation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import restfulapi.service.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({BikeController.class, StationController.class})
class BikeControllerTest {

    private static final BikeView CITY = new BikeView("CITY0001", "Citybike 3", "CITY", false, 4L);
    private static final BikeView CARGO = new BikeView("LAST0001", "Lastenrad", "CARGO", true, null);
    private static final StationView WESTBAHNHOF = new StationView(4, "Westbahnhof", 24, 7);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BikeService bikeService;

    private static PageImpl<BikeView> page(Pageable pageable, long total, BikeView... bikes) {
        return new PageImpl<>(List.of(bikes), pageable, total);
    }

    @Test
    void verify_bike_page_with_links() throws Exception {
        when(bikeService.findBikes(any(Pageable.class))).thenAnswer(call -> page(call.getArgument(0), 23, CITY, CARGO));

        mockMvc.perform(get("/api/bikes").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/hal+json"))
                .andExpect(jsonPath("$._embedded.bikes", hasSize(2)))
                .andExpect(jsonPath("$._embedded.bikes[0].inventory-number").value("CITY0001"))
                .andExpect(jsonPath("$._embedded.bikes[0]._links.self.href", endsWith("/api/bikes/CITY0001")))
                .andExpect(jsonPath("$._embedded.bikes[0]._links.station.href", endsWith("/api/stations/4")))
                .andExpect(jsonPath("$._embedded.bikes[1]._links.station").doesNotExist())
                .andExpect(jsonPath("$._links.next.href", containsString("page=2")))
                .andExpect(jsonPath("$._links.prev.href", containsString("page=0")))
                .andExpect(jsonPath("$.page.totalElements").value(23))
                .andExpect(jsonPath("$.page.totalPages").value(12));
        verify(bikeService).findBikes(PageRequest.of(1, 2, Sort.by("inventoryNumber")));
    }

    @Test
    void verify_bike_page_defaults() throws Exception {
        when(bikeService.findBikes(any(Pageable.class))).thenAnswer(call -> page(call.getArgument(0), 0));

        mockMvc.perform(get("/api/bikes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded").doesNotExist())
                .andExpect(jsonPath("$.page.totalElements").value(0));
        verify(bikeService).findBikes(PageRequest.of(0, 10, Sort.by("inventoryNumber")));
    }

    @Test
    void verify_bike_page_sorted() throws Exception {
        when(bikeService.findBikes(any(Pageable.class))).thenAnswer(call -> page(call.getArgument(0), 0));

        mockMvc.perform(get("/api/bikes").param("sort", "model,desc"));
        verify(bikeService).findBikes(PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "model")));
    }

    @Test
    void verify_last_page_has_no_next() throws Exception {
        when(bikeService.findBikes(any(Pageable.class))).thenAnswer(call -> page(call.getArgument(0), 3, CITY));

        mockMvc.perform(get("/api/bikes").param("page", "1").param("size", "2"))
                .andExpect(jsonPath("$._links.next").doesNotExist())
                .andExpect(jsonPath("$._links.last.href", containsString("page=1")));
    }

    @Test
    void verify_bike() throws Exception {
        when(bikeService.findBike("CITY0001")).thenReturn(Optional.of(CITY));

        mockMvc.perform(get("/api/bikes/CITY0001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("Citybike 3"))
                .andExpect(jsonPath("$.station-id").value(4))
                .andExpect(jsonPath("$._links.self.href").value("http://localhost/api/bikes/CITY0001"))
                .andExpect(jsonPath("$._links.rentals.href").value("http://localhost/api/bikes/CITY0001/rentals"))
                .andExpect(jsonPath("$._links.station.href").value("http://localhost/api/stations/4"));
    }

    @Test
    void verify_bike_not_found() throws Exception {
        when(bikeService.findBike("NONE0000")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/bikes/NONE0000")).andExpect(status().isNotFound());
    }

    @Test
    void verify_stations() throws Exception {
        when(bikeService.findStations()).thenReturn(List.of(WESTBAHNHOF));

        mockMvc.perform(get("/api/stations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.stations[0].name").value("Westbahnhof"))
                .andExpect(jsonPath("$._embedded.stations[0]._links.bikes.href", containsString("/api/stations/4/bikes")))
                .andExpect(jsonPath("$._links.self.href").value("http://localhost/api/stations"));
    }

    @Test
    void verify_bikes_at_station() throws Exception {
        when(bikeService.bikesAt(eq(4L), any(Pageable.class))).thenAnswer(call -> page(call.getArgument(1), 1, CITY));

        mockMvc.perform(get("/api/stations/4/bikes").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.bikes", hasSize(1)))
                .andExpect(jsonPath("$.page.size").value(5));
        verify(bikeService).bikesAt(4L, PageRequest.of(0, 5));
    }

    @Test
    void verify_bikes_at_unknown_station() throws Exception {
        when(bikeService.bikesAt(eq(99L), any(Pageable.class))).thenThrow(new StationNotFoundException(99));

        mockMvc.perform(get("/api/stations/99/bikes"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("no station 99"));
    }

    @Test
    void verify_rentals() throws Exception {
        when(bikeService.rentals("CITY0001")).thenReturn(List.of(
                new RentalView(1, "lena@example.com", LocalDateTime.of(2026, 11, 2, 8, 0), null)));

        mockMvc.perform(get("/api/bikes/CITY0001/rentals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.rentalViewList[0].rented-at").value("2026-11-02T08:00:00"))
                .andExpect(jsonPath("$._links.bike.href").value("http://localhost/api/bikes/CITY0001"));
    }

    @Test
    void verify_rent() throws Exception {
        RentalCreateCmd rental = new RentalCreateCmd("lena@example.com");
        when(bikeService.rent("CITY0001", rental))
                .thenReturn(new RentalView(17, "lena@example.com", LocalDateTime.of(2026, 11, 2, 8, 0), null));

        mockMvc.perform(post("/api/bikes/CITY0001/rentals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer": "lena@example.com"}"""))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/bikes/CITY0001/rentals/17"))
                .andExpect(jsonPath("$.id").value(17));
    }

    @Test
    void verify_rent_invalid_customer() throws Exception {
        mockMvc.perform(post("/api/bikes/CITY0001/rentals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer": "not-an-email"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("customer")));
        verifyNoInteractions(bikeService);
    }

    @Test
    void verify_rent_already_rented() throws Exception {
        when(bikeService.rent(eq("CITY0001"), any())).thenThrow(new BikeAlreadyRentedException("CITY0001"));

        mockMvc.perform(post("/api/bikes/CITY0001/rentals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customer": "lena@example.com"}"""))
                .andExpect(status().isConflict());
    }

    @Test
    void verify_rental_not_found() throws Exception {
        when(bikeService.rental("CITY0001", 99)).thenThrow(new RentalNotFoundException(99));

        mockMvc.perform(get("/api/bikes/CITY0001/rentals/99")).andExpect(status().isNotFound());
    }
}
