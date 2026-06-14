package ua.opnu.labwork2.Repositories;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.opnu.labwork2.Models.Tables;

import java.util.List;

@Repository
public interface TableRepository extends JpaRepository<Tables, Long> {
    List<Tables> findByRestaurantId(Long restaurantId);
    List<Tables> findByTypesId(Integer typeId);
}