package ua.opnu.labwork2.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ua.opnu.labwork2.Data.Status;

import java.time.LocalDateTime;

@Schema(description = "Дані для створення або оновлення бронювання")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationRequestDto {

    @Schema(
        description = "Дата та час бронювання. Повинні бути у майбутньому відносно поточного моменту",
        example = "2025-12-31T19:00:00",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "Reservation time must not be null")
    @Future(message = "Reservation time must be in the future")
    private LocalDateTime reservationTime;

    @Schema(
        description = "Кількість гостей. Не може перевищувати місткість обраного столу",
        example = "3",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @Min(value = 1, message = "Guests count must be at least 1")
    private int guestsCount;

    @Schema(
        description = "Ідентифікатор клієнта, який робить бронювання",
        example = "1",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "Customer ID must not be null")
    private Long customerId;

    @Schema(
        description = "Ідентифікатор столу, що бронюється",
        example = "5",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "Table ID must not be null")
    private Long tableId;

    @Schema(
        description = "Ідентифікатор ресторану, в якому розташований стіл",
        example = "2",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "Restaurant ID must not be null")
    private Long restaurantId;

    @Schema(
            description = "Статус доступності стола",
            example = "2",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "Restaurant ID must not be null")
    private Status status ;
}
