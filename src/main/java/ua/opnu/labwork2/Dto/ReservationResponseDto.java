package ua.opnu.labwork2.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ua.opnu.labwork2.Data.Status;

import java.time.LocalDateTime;

@Schema(description = "Дані бронювання, що повертаються клієнту")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponseDto {

    @Schema(description = "Унікальний ідентифікатор бронювання", example = "1")
    private Long id;

    @Schema(description = "Дата та час бронювання", example = "2025-12-31T19:00:00")
    private LocalDateTime reservationTime;

    @Schema(description = "Кількість гостей", example = "3")
    private int guestsCount;

    @Schema(
        description = "Поточний статус бронювання. FREE — стіл вільний, TAKEN — заброньований",
        example = "TAKEN"
    )
    private Status status;

    @Schema(description = "Ідентифікатор клієнта, що зробив бронювання", example = "1")
    private Long customerId;

    @Schema(description = "Ідентифікатор заброньованого столу", example = "5")
    private Long tableId;

    @Schema(description = "Ідентифікатор ресторану", example = "2")
    private Long restaurantId;
}
