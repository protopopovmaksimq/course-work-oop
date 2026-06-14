package ua.opnu.labwork2.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.opnu.labwork2.Data.Status;
import ua.opnu.labwork2.Models.Reservation;

import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByStatus(Status status);
    List<Reservation> findByCustomerId(Long customerId);
    List<Reservation> findByRestaurantId(Long restaurantId);
    List<Reservation> findByTableId(Long tableId);
}