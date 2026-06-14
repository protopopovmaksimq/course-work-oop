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
import ua.opnu.labwork2.Dto.CustomerRequestDto;
import ua.opnu.labwork2.Dto.CustomerResponseDto;
import ua.opnu.labwork2.Dto.ErrorResponse;
import ua.opnu.labwork2.Dto.ReservationResponseDto;
import ua.opnu.labwork2.Models.Customer;
import ua.opnu.labwork2.Models.Reservation;
import ua.opnu.labwork2.Services.CustomerService;

import java.util.List;
import java.util.stream.Collectors;

@Tag(
    name = "Управління клієнтами",
    description = "Реєстрація клієнтів, перегляд та оновлення їх профілів, " +
                  "а також перегляд історії бронювань конкретного клієнта"
)
@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @Operation(
        summary = "Зареєструвати клієнта",
        description = "Створює новий профіль клієнта. " +
                      "Поля firstName, lastName та email є обов'язковими. " +
                      "Email перевіряється на відповідність формату (name@domain.com). " +
                      "Поле phone є необов'язковим, але якщо вказане — " +
                      "має містити 7–15 цифр і може починатися з '+'."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Клієнт успішно зареєстрований",
            content = @Content(schema = @Schema(implementation = CustomerResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Невалідні вхідні дані (некоректний email, порожні обов'язкові поля)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @PostMapping
    public ResponseEntity<CustomerResponseDto> create(
            @Valid @RequestBody CustomerRequestDto dto) {
        Customer saved = customerService.create(toEntity(dto));
        return ResponseEntity.ok(toDto(saved));
    }

    @Operation(
        summary = "Отримати всіх клієнтів",
        description = "Повертає список усіх зареєстрованих клієнтів системи."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Список клієнтів успішно отримано",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = CustomerResponseDto.class)))
        )
    })
    @GetMapping
    public ResponseEntity<List<CustomerResponseDto>> getAll() {
        return ResponseEntity.ok(
            customerService.getAll().stream().map(this::toDto).collect(Collectors.toList())
        );
    }

    @Operation(
        summary = "Знайти клієнта за ID",
        description = "Повертає профіль клієнта за його унікальним ідентифікатором."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Клієнт знайдений",
            content = @Content(schema = @Schema(implementation = CustomerResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Клієнт із вказаним ID не знайдений",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDto> getById(
            @Parameter(description = "Унікальний ідентифікатор клієнта", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(toDto(customerService.getById(id)));
    }

    @Operation(
        summary = "Оновити профіль клієнта",
        description = "Повністю оновлює дані клієнта. " +
                      "Вся валідація аналогічна до операції створення."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Профіль клієнта успішно оновлений",
            content = @Content(schema = @Schema(implementation = CustomerResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Невалідні вхідні дані",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Клієнт із вказаним ID не знайдений",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponseDto> update(
            @Parameter(description = "Унікальний ідентифікатор клієнта", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequestDto dto) {
        Customer updated = customerService.update(id, toEntity(dto));
        return ResponseEntity.ok(toDto(updated));
    }

    @Operation(
        summary = "Видалити клієнта",
        description = "Видаляє профіль клієнта із системи. " +
                      "Операція заблокована, якщо клієнт має активні бронювання — " +
                      "у такому випадку повертається 409 Conflict."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Клієнт успішно видалений"),
        @ApiResponse(
            responseCode = "404",
            description = "Клієнт із вказаним ID не знайдений",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Неможливо видалити клієнта — він має активні бронювання",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Унікальний ідентифікатор клієнта", example = "1")
            @PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Бронювання клієнта",
        description = "Повертає повну історію бронювань для вказаного клієнта."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Список бронювань отримано",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReservationResponseDto.class)))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Клієнт із вказаним ID не знайдений",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @GetMapping("/{id}/reservations")
    public ResponseEntity<List<ReservationResponseDto>> getReservations(
            @Parameter(description = "Унікальний ідентифікатор клієнта", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(
            customerService.getReservationsByCustomer(id).stream()
                .map(this::reservationToDto).collect(Collectors.toList())
        );
    }

    private Customer toEntity(CustomerRequestDto dto) {
        Customer c = new Customer();
        c.setFirstName(dto.getFirstName());
        c.setLastName(dto.getLastName());
        c.setEmail(dto.getEmail());
        c.setPhone(dto.getPhone());
        return c;
    }

    private CustomerResponseDto toDto(Customer c) {
        return CustomerResponseDto.builder()
                .id(c.getId())
                .firstName(c.getFirstName())
                .lastName(c.getLastName())
                .email(c.getEmail())
                .phone(c.getPhone())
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