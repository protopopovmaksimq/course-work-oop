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
import ua.opnu.labwork2.Models.TableType;
import ua.opnu.labwork2.Models.Tables;
import ua.opnu.labwork2.Services.TableTypeService;
import ua.opnu.labwork2.Services.TablesService;

import java.util.List;
import java.util.stream.Collectors;

@Tag(
    name = "Типи столів",
    description = "Довідник типів столів (VIP, тераса, біля вікна тощо) та операції " +
                  "призначення/зняття типів для конкретних столів"
)
@RestController
@RequiredArgsConstructor
public class TableTypeController {

    private final TableTypeService tableTypeService;
    private final TablesService tableService;

    @Operation(
        summary = "Створити тип столу",
        description = "Додає новий тип до довідника. " +
                      "Поле name є обов'язковим і повинне бути унікальним (2–50 символів). " +
                      "Поле description необов'язкове, максимум 255 символів."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Тип столу успішно створений",
            content = @Content(schema = @Schema(implementation = TableTypeResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Невалідні вхідні дані (порожня назва, перевищення довжини)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @PostMapping("/table-types")
    public ResponseEntity<TableTypeResponseDto> create(
            @Valid @RequestBody TableTypeRequestDto dto) {
        TableType saved = tableTypeService.create(toEntity(dto));
        return ResponseEntity.ok(toDto(saved));
    }

    @Operation(
        summary = "Отримати всі типи столів",
        description = "Повертає повний довідник типів столів."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Список типів отримано",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = TableTypeResponseDto.class)))
        )
    })
    @GetMapping("/table-types")
    public ResponseEntity<List<TableTypeResponseDto>> getAll() {
        return ResponseEntity.ok(
            tableTypeService.getAll().stream().map(this::toDto).collect(Collectors.toList())
        );
    }

    @Operation(
        summary = "Знайти тип за ID",
        description = "Повертає конкретний тип столу з довідника за його ідентифікатором."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Тип знайдений",
            content = @Content(schema = @Schema(implementation = TableTypeResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Тип із вказаним ID не знайдений",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @GetMapping("/table-types/{id}")
    public ResponseEntity<TableTypeResponseDto> getById(
            @Parameter(description = "Ідентифікатор типу столу", example = "1")
            @PathVariable Integer id) {
        return ResponseEntity.ok(toDto(tableTypeService.getById(id)));
    }

    @Operation(
        summary = "Видалити тип столу",
        description = "Видаляє тип із довідника. " +
                      "Зв'язки зі столами (many-to-many) автоматично знімаються."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Тип успішно видалений"),
        @ApiResponse(
            responseCode = "404",
            description = "Тип із вказаним ID не знайдений",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @DeleteMapping("/table-types/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Ідентифікатор типу столу", example = "1")
            @PathVariable Integer id) {
        tableTypeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Призначити тип столу",
        description = "Додає тип із довідника до вказаного столу. " +
                      "Якщо стіл вже має цей тип — дублювання не відбувається."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Тип успішно призначений",
            content = @Content(schema = @Schema(implementation = TableResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Стіл або тип із вказаним ID не знайдені",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @PostMapping("/tables/{id}/types/{typeId}")
    public ResponseEntity<TableResponseDto> addType(
            @Parameter(description = "ID столу", example = "1") @PathVariable Long id,
            @Parameter(description = "ID типу столу", example = "2") @PathVariable Integer typeId) {
        Tables table = tableService.getById(id);
        TableType type = tableTypeService.getById(typeId);
        if (!table.getTypes().contains(type)) {
            table.getTypes().add(type);
        }
        return ResponseEntity.ok(tableToDto(tableService.create(table)));
    }

    @Operation(
        summary = "Зняти тип зі столу",
        description = "Видаляє прив'язку типу до столу. " +
                      "Сам тип з довідника не видаляється."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Тип успішно знятий зі столу"),
        @ApiResponse(
            responseCode = "404",
            description = "Стіл або тип із вказаним ID не знайдені",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @DeleteMapping("/tables/{id}/types/{typeId}")
    public ResponseEntity<Void> removeType(
            @Parameter(description = "ID столу", example = "1") @PathVariable Long id,
            @Parameter(description = "ID типу столу", example = "2") @PathVariable Integer typeId) {
        Tables table = tableService.getById(id);
        TableType type = tableTypeService.getById(typeId);
        table.getTypes().remove(type);
        tableService.create(table);
        return ResponseEntity.noContent().build();
    }


    private TableType toEntity(TableTypeRequestDto dto) {
        TableType tt = new TableType();
        tt.setName(dto.getName());
        tt.setDescription(dto.getDescription());
        return tt;
    }

    private TableTypeResponseDto toDto(TableType tt) {
        return TableTypeResponseDto.builder()
                .id(tt.getId())
                .name(tt.getName())
                .description(tt.getDescription())
                .build();
    }

    private TableResponseDto tableToDto(Tables t) {
        List<TableTypeResponseDto> types = t.getTypes() == null ? List.of() :
                t.getTypes().stream().map(this::toDto).collect(Collectors.toList());
        return TableResponseDto.builder()
                .id(t.getId())
                .number(t.getNumber())
                .capacity(t.getCapacity())
                .restaurantId(t.getRestaurant() != null ? t.getRestaurant().getId() : null)
                .types(types)
                .build();
    }
}