package ua.opnu.labwork2.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Дані типу столу з довідника, що повертаються клієнту")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableTypeResponseDto {

    @Schema(description = "Унікальний ідентифікатор типу столу", example = "1")
    private Integer id;

    @Schema(description = "Назва типу столу", example = "VIP")
    private String name;

    @Schema(
        description = "Опис особливостей типу столу",
        example = "Окрема зала з підвищеним рівнем сервісу та приватністю"
    )
    private String description;
}
