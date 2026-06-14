package ua.opnu.labwork2.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.Data.Status;
import ua.opnu.labwork2.Data.exceptions.ResourceNotFoundException;
import ua.opnu.labwork2.Models.Reservation;
import ua.opnu.labwork2.Repositories.ReservationRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;

    public Reservation create(Reservation r) { return reservationRepository.save(r); }
    public List<Reservation> getAll() { return reservationRepository.findAll(); }

    public Reservation getById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    public Reservation update(Long id, Reservation updated) {
        Reservation existing = getById(id);
        existing.setReservationTime(updated.getReservationTime());
        existing.setGuestsCount(updated.getGuestsCount());
        existing.setStatus(updated.getStatus());
        existing.setTable(updated.getTable());
        existing.setRestaurant(updated.getRestaurant());
        return reservationRepository.save(existing);
    }

    public void delete(Long id) {
        getById(id);
        reservationRepository.deleteById(id);
    }

    public List<Reservation> getTaken() {
        return reservationRepository.findByStatus(Status.TAKEN);
    }
}