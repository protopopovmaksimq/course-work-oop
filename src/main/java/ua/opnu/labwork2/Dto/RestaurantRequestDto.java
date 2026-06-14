package ua.opnu.labwork2.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Дані для створення або оновлення ресторану")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantRequestDto {

    @Schema(
        description = "Офіційна назва ресторану",
        example = "Ресторан Козацька Хата",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Name must not be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Schema(
        description = "Поштова адреса ресторану (вулиця, номер будинку)",
        example = "вул. Дерибасівська, 15",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Address must not be blank")
    @Size(max = 200, message = "Address must not exceed 200 characters")
    private String address;

    @Schema(
        description = "Місто, в якому знаходиться ресторан",
        example = "Одеса",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "City must not be blank")
    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Schema(
        description = "Рейтинг ресторану у діапазоні від 0.0 до 5.0",
        example = "4.7",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    @DecimalMin(value = "0.0", inclusive = true, message = "Rating must be at least 0.0")
    @DecimalMax(value = "5.0", inclusive = true, message = "Rating must be at most 5.0")
    private Double rating;
}
