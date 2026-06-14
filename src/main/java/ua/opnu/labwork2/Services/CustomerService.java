package ua.opnu.labwork2.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.Data.exceptions.ConflictException;
import ua.opnu.labwork2.Data.exceptions.ResourceNotFoundException;
import ua.opnu.labwork2.Models.Customer;
import ua.opnu.labwork2.Models.Reservation;
import ua.opnu.labwork2.Repositories.CustomerRepository;
import ua.opnu.labwork2.Repositories.ReservationRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;

    public Customer create(Customer c) { return customerRepository.save(c); }
    public List<Customer> getAll() { return customerRepository.findAll(); }

    public Customer getById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    public Customer update(Long id, Customer updated) {
        Customer existing = getById(id);
        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setEmail(updated.getEmail());
        existing.setPhone(updated.getPhone());
        return customerRepository.save(existing);
    }

    public void delete(Long id) {
        getById(id);
        List<Reservation> reservations = reservationRepository.findByCustomerId(id);
        if (!reservations.isEmpty()) {
            throw new ConflictException(
                    "Cannot delete customer with id " + id + ": they have " +
                            reservations.size() + " active reservation(s)");
        }
        customerRepository.deleteById(id);
    }

    public List<Reservation> getReservationsByCustomer(Long customerId) {
        return reservationRepository.findByCustomerId(customerId);
    }
}