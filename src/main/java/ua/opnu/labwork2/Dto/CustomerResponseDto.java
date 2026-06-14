package ua.opnu.labwork2.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Дані профілю клієнта, що повертаються клієнту")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponseDto {

    @Schema(description = "Унікальний ідентифікатор клієнта", example = "1")
    private Long id;

    @Schema(description = "Ім'я клієнта", example = "Олексій")
    private String firstName;

    @Schema(description = "Прізвище клієнта", example = "Шевченко")
    private String lastName;

    @Schema(description = "Електронна пошта клієнта", example = "oleksiy.shevchenko@gmail.com")
    private String email;

    @Schema(description = "Номер телефону клієнта", example = "+380501234567")
    private String phone;
}
