package ua.opnu.labwork2.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.Data.exceptions.ResourceNotFoundException;
import ua.opnu.labwork2.Models.Reservation;
import ua.opnu.labwork2.Models.Restaurant;
import ua.opnu.labwork2.Models.Tables;
import ua.opnu.labwork2.Repositories.ReservationRepository;
import ua.opnu.labwork2.Repositories.RestaurantRepository;
import ua.opnu.labwork2.Repositories.TableRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    public Restaurant create(Restaurant r) { return restaurantRepository.save(r); }
    public List<Restaurant> getAll() { return restaurantRepository.findAll(); }

    public Restaurant getById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
    }

    public Restaurant update(Long id, Restaurant updated) {
        Restaurant existing = getById(id);
        existing.setName(updated.getName());
        existing.setAddress(updated.getAddress());
        existing.setCity(updated.getCity());
        existing.setRating(updated.getRating());
        return restaurantRepository.save(existing);
    }

    public void delete(Long id) {
        getById(id);
        restaurantRepository.deleteById(id);
    }

    public List<Tables> getTablesByRestaurant(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId);
    }

    public List<Reservation> getReservationsByRestaurant(Long restaurantId) {
        return reservationRepository.findByRestaurantId(restaurantId);
    }
}