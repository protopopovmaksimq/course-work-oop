package ua.opnu.labwork2.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Дані для реєстрації або оновлення профілю клієнта")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRequestDto {

    @Schema(
        description = "Ім'я клієнта",
        example = "Олексій",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "First name must not be blank")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    private String firstName;

    @Schema(
        description = "Прізвище клієнта",
        example = "Шевченко",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Last name must not be blank")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    private String lastName;

    @Schema(
        description = "Електронна пошта клієнта. Використовується як унікальний контактний ідентифікатор",
        example = "oleksiy.shevchenko@gmail.com",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Email must not be blank")
    @Email(message = "Email must be a valid address")
    private String email;

    @Schema(
        description = "Номер телефону клієнта. Необов'язкове поле. " +
                      "Допустимий формат: 7–15 цифр, може починатися з '+'",
        example = "+380501234567",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    @Pattern(
        regexp = "^\\+?[0-9]{7,15}$",
        message = "Phone must contain 7–15 digits and may start with +"
    )
    private String phone;
}
