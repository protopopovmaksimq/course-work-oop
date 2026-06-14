package ua.opnu.labwork2.Controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.opnu.labwork2.Dto.ErrorResponse;
import ua.opnu.labwork2.Dto.ReservationRequestDto;
import ua.opnu.labwork2.Dto.ReservationResponseDto;
import ua.opnu.labwork2.Models.Reservation;
import ua.opnu.labwork2.Services.CustomerService;
import ua.opnu.labwork2.Services.ReservationService;
import ua.opnu.labwork2.Services.RestaurantService;
import ua.opnu.labwork2.Services.TablesService;

import java.util.List;
import java.util.stream.Collectors;

@Tag(
    name = "Управління бронюваннями",
    description = "Створення, перегляд, оновлення та скасування бронювань столів у ресторанах. " +
                  "Дозволяє також отримувати список активних (TAKEN) бронювань"
)
@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;
    private final CustomerService customerService;
    private final TablesService tablesService;
    private final RestaurantService restaurantService;

    @Operation(
        summary = "Створити бронювання",
        description = "Реєструє нове бронювання столу. " +
                      "Час бронювання обов'язково має бути у майбутньому. " +
                      "Кількість гостей не може перевищувати місткість обраного столу. " +
                      "Статус автоматично встановлюється як TAKEN. " +
                      "Обов'язкові поля: reservationTime, customerId, tableId, restaurantId."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Бронювання успішно створене",
            content = @Content(schema = @Schema(implementation = ReservationResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Невалідні дані — час у минулому, кількість гостей перевищує місткість столу",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Клієнт, стіл або ресторан із вказаним ID не знайдені",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @PostMapping
    public ResponseEntity<ReservationResponseDto> create(
            @Valid @RequestBody ReservationRequestDto dto) {
        Reservation reservation = new Reservation();
        reservation.setReservationTime(dto.getReservationTime());
        reservation.setGuestsCount(dto.getGuestsCount());

        if (dto.getCustomerId() != null) {
            reservation.setCustomer(customerService.getById(dto.getCustomerId()));
        }
        if (dto.getTableId() != null) {
            reservation.setTable(tablesService.getById(dto.getTableId()));
        }
        if (dto.getRestaurantId() != null) {
            reservation.setRestaurant(restaurantService.getById(dto.getRestaurantId()));
        }

        Reservation saved = reservationService.create(reservation);
        return ResponseEntity.ok(toDto(saved));
    }

    @Operation(
        summary = "Отримати всі бронювання",
        description = "Повертає повний список бронювань незалежно від їх статусу."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Список бронювань отримано",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReservationResponseDto.class)))
        )
    })
    @GetMapping
    public ResponseEntity<List<ReservationResponseDto>> getAll() {
        return ResponseEntity.ok(
            reservationService.getAll().stream().map(this::toDto).collect(Collectors.toList())
        );
    }

    @Operation(
        summary = "Знайти бронювання за ID",
        description = "Повертає детальну інформацію про конкретне бронювання."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Бронювання знайдене",
            content = @Content(schema = @Schema(implementation = ReservationResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Бронювання із вказаним ID не знайдене",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponseDto> getById(
            @Parameter(description = "Унікальний ідентифікатор бронювання", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(toDto(reservationService.getById(id)));
    }

    @Operation(
        summary = "Оновити бронювання",
        description = "Оновлює час, кількість гостей або статус існуючого бронювання. " +
                      "Час бронювання залишається валідним лише якщо він у майбутньому."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Бронювання успішно оновлене",
            content = @Content(schema = @Schema(implementation = ReservationResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Невалідні вхідні дані",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Бронювання із вказаним ID не знайдене",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponseDto> update(
            @Parameter(description = "Унікальний ідентифікатор бронювання", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequestDto dto) {
        Reservation patch = new Reservation();
        patch.setReservationTime(dto.getReservationTime());
        patch.setGuestsCount(dto.getGuestsCount());
        patch.setStatus(dto.getStatus());

        if (dto.getTableId() != null) {
            patch.setTable(tablesService.getById(dto.getTableId()));
        }
        if (dto.getRestaurantId() != null) {
            patch.setRestaurant(restaurantService.getById(dto.getRestaurantId()));
        }

        Reservation updated = reservationService.update(id, patch);
        return ResponseEntity.ok(toDto(updated));
    }

    @Operation(
        summary = "Скасувати бронювання",
        description = "Видаляє бронювання із системи. Операція є незворотною."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Бронювання успішно скасоване"),
        @ApiResponse(
            responseCode = "404",
            description = "Бронювання із вказаним ID не знайдене",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(
            @Parameter(description = "Унікальний ідентифікатор бронювання", example = "1")
            @PathVariable Long id) {
        reservationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Активні бронювання",
        description = "Повертає список усіх бронювань зі статусом TAKEN."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Список активних бронювань отримано",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReservationResponseDto.class)))
        )
    })
    @GetMapping("/active")
    public ResponseEntity<List<ReservationResponseDto>> getActive() {
        return ResponseEntity.ok(
            reservationService.getTaken().stream().map(this::toDto).collect(Collectors.toList())
        );
    }

    private ReservationResponseDto toDto(Reservation r) {
        return ReservationResponseDto.builder()
                .id(r.getId())
                .reservationTime(r.getReservationTime())
                .guestsCount(r.getGuestsCount())
                .status(r.getStatus())
                .customerId(r.getCustomer() != null ? r.getCustomer().getId() : null)
                .tableId(r.getTable() != null ? r.getTable().getId() : null)
                .restaurantId(r.getRestaurant() != null ? r.getRestaurant().getId() : null)
                .build();
    }
}