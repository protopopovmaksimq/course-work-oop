package ua.opnu.labwork2.Models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "table_types")
@Getter @Setter
@AllArgsConstructor @NoArgsConstructor
public class TableType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    private String description;

    @ManyToMany(mappedBy = "types")
    @JsonIgnore
    private List<Tables> tables = new ArrayList<>();
}