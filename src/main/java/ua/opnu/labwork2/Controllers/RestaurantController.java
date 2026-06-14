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
import ua.opnu.labwork2.Dto.*;
import ua.opnu.labwork2.Dto.ErrorResponse;
import ua.opnu.labwork2.Dto.ReservationResponseDto;
import ua.opnu.labwork2.Dto.RestaurantRequestDto;
import ua.opnu.labwork2.Dto.RestaurantResponseDto;
import ua.opnu.labwork2.Dto.TableResponseDto;
import ua.opnu.labwork2.Dto.TableTypeResponseDto;
import ua.opnu.labwork2.Models.Reservation;
import ua.opnu.labwork2.Models.Restaurant;
import ua.opnu.labwork2.Models.Tables;
import ua.opnu.labwork2.Services.RestaurantService;

import java.util.List;
import java.util.stream.Collectors;

@Tag(
    name = "Управління ресторанами",
    description = "Операції зі створення, перегляду, редагування та видалення ресторанів, " +
                  "а також отримання пов'язаних столів та бронювань"
)
@RestController
@RequestMapping("/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    @Operation(
        summary = "Створити ресторан",
        description = "Реєструє новий ресторан у системі. " +
                      "Поля name, address та city є обов'язковими. " +
                      "Рейтинг повинен бути у діапазоні від 0.0 до 5.0."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Ресторан успішно створений",
            content = @Content(schema = @Schema(implementation = RestaurantResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Невалідні вхідні дані (порожні поля, рейтинг поза діапазоном)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @PostMapping
    public ResponseEntity<RestaurantResponseDto> create(
            @Valid @RequestBody RestaurantRequestDto dto) {
        Restaurant saved = restaurantService.create(toEntity(dto));
        return ResponseEntity.ok(toDto(saved));
    }

    @Operation(
        summary = "Отримати всі ресторани",
        description = "Повертає список усіх ресторанів, зареєстрованих у системі."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Список ресторанів успішно отримано",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = RestaurantResponseDto.class)))
        )
    })
    @GetMapping
    public ResponseEntity<List<RestaurantResponseDto>> getAll() {
        return ResponseEntity.ok(
            restaurantService.getAll().stream().map(this::toDto).collect(Collectors.toList())
        );
    }

    @Operation(
        summary = "Знайти ресторан за ID",
        description = "Повертає повну інформацію про ресторан за його унікальним ідентифікатором."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Ресторан знайдений",
            content = @Content(schema = @Schema(implementation = RestaurantResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Ресторан із вказаним ID не знайдений",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponseDto> getById(
            @Parameter(description = "Унікальний ідентифікатор ресторану", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(toDto(restaurantService.getById(id)));
    }

    @Operation(
        summary = "Оновити ресторан",
        description = "Повністю оновлює дані ресторану за ID. " +
                      "Всі поля тіла запиту проходять ту саму валідацію, що і при створенні."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Дані ресторану успішно оновлені",
            content = @Content(schema = @Schema(implementation = RestaurantResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Невалідні вхідні дані",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Ресторан із вказаним ID не знайдений",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @PutMapping("/{id}")
    public ResponseEntity<RestaurantResponseDto> update(
            @Parameter(description = "Унікальний ідентифікатор ресторану", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody RestaurantRequestDto dto) {
        Restaurant updated = restaurantService.update(id, toEntity(dto));
        return ResponseEntity.ok(toDto(updated));
    }

    @Operation(
        summary = "Видалити ресторан",
        description = "Видаляє ресторан та всі пов'язані з ним столи і бронювання (cascade). " +
                      "Операція є незворотною."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Ресторан успішно видалений"),
        @ApiResponse(
            responseCode = "404",
            description = "Ресторан із вказаним ID не знайдений",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Унікальний ідентифікатор ресторану", example = "1")
            @PathVariable Long id) {
        restaurantService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Столи ресторану",
        description = "Повертає список усіх столів, що належать вказаному ресторану."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Список столів отримано",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = TableResponseDto.class)))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Ресторан із вказаним ID не знайдений",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @GetMapping("/{id}/tables")
    public ResponseEntity<List<TableResponseDto>> getTables(
            @Parameter(description = "Унікальний ідентифікатор ресторану", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(
            restaurantService.getTablesByRestaurant(id).stream()
                .map(this::tableToDto).collect(Collectors.toList())
        );
    }

    @Operation(
        summary = "Бронювання ресторану",
        description = "Повертає список усіх бронювань, що прив'язані до вказаного ресторану."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Список бронювань отримано",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReservationResponseDto.class)))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Ресторан із вказаним ID не знайдений",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @GetMapping("/{id}/reservations")
    public ResponseEntity<List<ReservationResponseDto>> getReservations(
            @Parameter(description = "Унікальний ідентифікатор ресторану", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(
            restaurantService.getReservationsByRestaurant(id).stream()
                .map(this::reservationToDto).collect(Collectors.toList())
        );
    }


    private Restaurant toEntity(RestaurantRequestDto dto) {
        Restaurant r = new Restaurant();
        r.setName(dto.getName());
        r.setAddress(dto.getAddress());
        r.setCity(dto.getCity());
        r.setRating(dto.getRating());
        return r;
    }

    private RestaurantResponseDto toDto(Restaurant r) {
        return RestaurantResponseDto.builder()
                .id(r.getId())
                .name(r.getName())
                .address(r.getAddress())
                .city(r.getCity())
                .rating(r.getRating())
                .build();
    }

    private TableResponseDto tableToDto(Tables t) {
        List<TableTypeResponseDto> types = t.getTypes() == null ? List.of() :
                t.getTypes().stream()
                        .map(tt -> TableTypeResponseDto.builder()
                                .id(tt.getId())
                                .name(tt.getName())
                                .description(tt.getDescription())
                                .build())
                        .collect(Collectors.toList());
        return TableResponseDto.builder()
                .id(t.getId())
                .number(t.getNumber())
                .capacity(t.getCapacity())
                .restaurantId(t.getRestaurant() != null ? t.getRestaurant().getId() : null)
                .types(types)
                .build();
    }

    private ReservationResponseDto reservationToDto(Reservation r) {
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