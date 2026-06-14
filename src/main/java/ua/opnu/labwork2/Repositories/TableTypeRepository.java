package ua.opnu.labwork2.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.opnu.labwork2.Models.TableType;

@Repository
public interface TableTypeRepository extends JpaRepository<TableType, Integer> {}