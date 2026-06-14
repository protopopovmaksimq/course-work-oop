package ua.opnu.labwork2.Dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Уніфікована структура відповіді при виникненні помилки")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    @Schema(
        description = "HTTP-код статусу відповіді",
        example = "404"
    )
    private int status;

    @Schema(
        description = "Текстове представлення HTTP-статусу",
        example = "Not Found"
    )
    private String error;

    @Schema(
        description = "Детальний опис причини помилки",
        example = "Restaurant with id 5 not found"
    )
    private String message;

    @Schema(
        description = "Дата та час виникнення помилки на сервері",
        example = "2025-10-15T14:32:00"
    )
    private LocalDateTime timestamp;

    @Schema(
        description = "Список помилок валідації окремих полів. " +
                      "Присутній лише при відповіді 400 з помилкою валідації (Bean Validation)",
        example = "['email': must be a well-formed email address, 'firstName': must not be blank]"
    )
    private List<String> fieldErrors;
}
