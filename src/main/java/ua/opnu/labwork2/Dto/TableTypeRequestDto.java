package ua.opnu.labwork2.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Дані для створення нового типу столу у довіднику")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableTypeRequestDto {

    @Schema(
        description = "Коротка назва типу столу",
        example = "VIP",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Name must not be blank")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    private String name;

    @Schema(
        description = "Детальний опис особливостей типу столу",
        example = "Окрема зала з підвищеним рівнем сервісу та приватністю",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;
}
