package cl.duoc.api_milsabores.common.error;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.Map;

@Schema(description = "Formato único de error de la API")
public record ApiError(
        @Schema(example = "400") int status,
        @Schema(example = "Hay datos inválidos en la solicitud.") String mensaje,
        @Schema(description = "Errores por campo, si los hay") Map<String, String> errores,
        Instant timestamp) {

    public static ApiError of(int status, String mensaje, Map<String, String> errores) {
        return new ApiError(status, mensaje, errores, Instant.now());
    }
}
