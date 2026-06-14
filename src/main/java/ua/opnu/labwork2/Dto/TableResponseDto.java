package ua.opnu.labwork2.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "Дані столу, що повертаються клієнту")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableResponseDto {

    @Schema(description = "Унікальний ідентифікатор столу", example = "1")
    private Long id;

    @Schema(description = "Мітка (номер) столу у межах ресторану", example = "A-12")
    private String number;

    @Schema(description = "Максимальна місткість столу (кількість гостей)", example = "4")
    private Integer capacity;

    @Schema(description = "Ідентифікатор ресторану, якому належить стіл", example = "1")
    private Long restaurantId;

    @Schema(description = "Список типів, призначених цьому столу")
    private List<TableTypeResponseDto> types;
}
