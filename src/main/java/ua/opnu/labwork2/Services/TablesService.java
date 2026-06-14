package ua.opnu.labwork2.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.Data.exceptions.ResourceNotFoundException;
import ua.opnu.labwork2.Models.Reservation;
import ua.opnu.labwork2.Models.Tables;
import ua.opnu.labwork2.Repositories.ReservationRepository;
import ua.opnu.labwork2.Repositories.TableRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TablesService {

    private final TableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    public Tables create(Tables t) { return tableRepository.save(t); }
    public List<Tables> getAll() { return tableRepository.findAll(); }

    public Tables getById(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table", id));
    }

    public Tables update(Long id, Tables updated) {
        Tables existing = getById(id);
        existing.setNumber(updated.getNumber());
        existing.setCapacity(updated.getCapacity());
        return tableRepository.save(existing);
    }

    public void delete(Long id) {
        getById(id);
        tableRepository.deleteById(id);
    }

    public List<Tables> getByRestaurantId(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId);
    }

    public List<Reservation> getReservationsByTable(Long tableId) {
        return reservationRepository.findByTableId(tableId);
    }
}