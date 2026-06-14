package ua.opnu.labwork2.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Дані для створення або оновлення столу")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableRequestDto {

    @Schema(
        description = "Унікальний номер (мітка) столу у межах ресторану",
        example = "A-12",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Table number must not be blank")
    @Size(max = 20, message = "Table number must not exceed 20 characters")
    private String number;

    @Schema(
        description = "Максимальна кількість гостей за столом. Мінімальне значення — 1",
        example = "4",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "Capacity must not be null")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    @Schema(
        description = "Ідентифікатор ресторану, до якого належить стіл",
        example = "1",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "Restaurant ID must not be null")
    private Long restaurantId;
}
