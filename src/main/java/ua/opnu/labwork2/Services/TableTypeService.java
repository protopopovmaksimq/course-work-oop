package ua.opnu.labwork2.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.Data.exceptions.ResourceNotFoundException;
import ua.opnu.labwork2.Models.TableType;
import ua.opnu.labwork2.Repositories.TableTypeRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TableTypeService {

    private final TableTypeRepository tableTypeRepository;

    public TableType create(TableType t) { return tableTypeRepository.save(t); }
    public List<TableType> getAll() { return tableTypeRepository.findAll(); }

    public TableType getById(Integer id) {
        return tableTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TableType", id));
    }

    public void delete(Integer id) {
        getById(id);
        tableTypeRepository.deleteById(id);
    }
}