package restfulapi.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Stub: the controller tests replace it with a mock. */
@Service
public class BikeService {

    public Page<BikeView> findBikes(Pageable pageable) {
        return Page.empty(pageable);
    }

    public Optional<BikeView> findBike(String inventoryNumber) {
        return Optional.empty();
    }

    public List<StationView> findStations() {
        return List.of();
    }

    public Optional<StationView> findStation(long id) {
        return Optional.empty();
    }

    public Page<BikeView> bikesAt(long stationId, Pageable pageable) {
        throw new StationNotFoundException(stationId);
    }

    public List<RentalView> rentals(String inventoryNumber) {
        throw new BikeNotFoundException(inventoryNumber);
    }

    public RentalView rental(String inventoryNumber, long rentalId) {
        throw new BikeNotFoundException(inventoryNumber);
    }

    public RentalView rent(String inventoryNumber, RentalCreateCmd rental) {
        throw new BikeNotFoundException(inventoryNumber);
    }
}
