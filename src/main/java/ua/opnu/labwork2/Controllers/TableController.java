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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.opnu.labwork2.Dto.ErrorResponse;
import ua.opnu.labwork2.Dto.ReservationResponseDto;
import ua.opnu.labwork2.Dto.TableRequestDto;
import ua.opnu.labwork2.Dto.TableResponseDto;
import ua.opnu.labwork2.Dto.TableTypeResponseDto;
import ua.opnu.labwork2.Models.Reservation;
import ua.opnu.labwork2.Models.Tables;
import ua.opnu.labwork2.Services.TablesService;

import java.util.List;
import java.util.stream.Collectors;

@Tag(
    name = "Управління столами",
    description = "Додавання столів до ресторанів, перегляд, оновлення характеристик (номер, місткість) " +
                  "та отримання бронювань конкретного столу"
)
@RestController
@RequestMapping("/tables")
@RequiredArgsConstructor
public class TableController {

    private final TablesService tableService;

    @Operation(
        summary = "Додати стіл",
        description = "Створює новий стіл і прив'язує його до ресторану за restaurantId. " +
                      "Номер столу (number) — унікальний рядковий ідентифікатор у межах ресторану. " +
                      "Місткість (capacity) повинна бути не менше 1."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Стіл успішно доданий",
            content = @Content(schema = @Schema(implementation = TableResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Невалідні вхідні дані (порожній номер, місткість < 1, відсутній restaurantId)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Ресторан із вказаним restaurantId не знайдений",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @PostMapping
    public ResponseEntity<TableResponseDto> create(
            @Valid @RequestBody TableRequestDto dto) {
        Tables table = new Tables();
        table.setNumber(dto.getNumber());
        table.setCapacity(dto.getCapacity());
        Tables saved = tableService.create(table);
        return ResponseEntity.ok(toDto(saved));
    }

    @Operation(
        summary = "Отримати всі столи",
        description = "Повертає список усіх столів усіх ресторанів системи."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Список столів отримано",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = TableResponseDto.class)))
        )
    })
    @GetMapping
    public ResponseEntity<List<TableResponseDto>> getAll() {
        return ResponseEntity.ok(
            tableService.getAll().stream().map(this::toDto).collect(Collectors.toList())
        );
    }

    @Operation(
        summary = "Знайти стіл за ID",
        description = "Повертає детальну інформацію про стіл, включаючи прив'язані типи."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Стіл знайдений",
            content = @Content(schema = @Schema(implementation = TableResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Стіл із вказаним ID не знайдений",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<TableResponseDto> getById(
            @Parameter(description = "Унікальний ідентифікатор столу", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(toDto(tableService.getById(id)));
    }

    @Operation(
        summary = "Оновити стіл",
        description = "Оновлює номер, місткість та ресторан столу. " +
                      "Валідація аналогічна до операції створення."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Стіл успішно оновлений",
            content = @Content(schema = @Schema(implementation = TableResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Невалідні вхідні дані",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Стіл або ресторан із вказаним ID не знайдені",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @PutMapping("/{id}")
    public ResponseEntity<TableResponseDto> update(
            @Parameter(description = "Унікальний ідентифікатор столу", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody TableRequestDto dto) {
        Tables patch = new Tables();
        patch.setNumber(dto.getNumber());
        patch.setCapacity(dto.getCapacity());
        Tables updated = tableService.update(id, patch);
        return ResponseEntity.ok(toDto(updated));
    }

    @Operation(
        summary = "Видалити стіл",
        description = "Видаляє стіл та всі пов'язані бронювання (cascade). Операція незворотна."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Стіл успішно видалений"),
        @ApiResponse(
            responseCode = "404",
            description = "Стіл із вказаним ID не знайдений",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Унікальний ідентифікатор столу", example = "1")
            @PathVariable Long id) {
        tableService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Столи за рестораном",
        description = "Повертає список усіх столів, що належать конкретному ресторану."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Список столів отримано",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = TableResponseDto.class)))
        )
    })
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<TableResponseDto>> getByRestaurant(
            @Parameter(description = "ID ресторану для фільтрації", example = "1")
            @PathVariable Long restaurantId) {
        return ResponseEntity.ok(
            tableService.getByRestaurantId(restaurantId).stream()
                .map(this::toDto).collect(Collectors.toList())
        );
    }

    @Operation(
        summary = "Бронювання столу",
        description = "Повертає список усіх бронювань, зроблених для конкретного столу."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Список бронювань отримано",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReservationResponseDto.class)))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Стіл із вказаним ID не знайдений",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @GetMapping("/{id}/reservations")
    public ResponseEntity<List<ReservationResponseDto>> getReservations(
            @Parameter(description = "Унікальний ідентифікатор столу", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(
            tableService.getReservationsByTable(id).stream()
                .map(this::reservationToDto).collect(Collectors.toList())
        );
    }

    private TableResponseDto toDto(Tables t) {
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