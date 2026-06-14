package ua.opnu.labwork2.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Дані ресторану, що повертаються клієнту")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantResponseDto {

    @Schema(description = "Унікальний ідентифікатор ресторану", example = "1")
    private Long id;

    @Schema(description = "Офіційна назва ресторану", example = "Ресторан Козацька Хата")
    private String name;

    @Schema(description = "Поштова адреса ресторану", example = "вул. Дерибасівська, 15")
    private String address;

    @Schema(description = "Місто розташування ресторану", example = "Одеса")
    private String city;

    @Schema(description = "Рейтинг ресторану від 0.0 до 5.0", example = "4.7")
    private Double rating;
}
