package cl.duoc.api_milsabores.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Sesión iniciada. El refresh token viaja aparte, en la cookie HttpOnly ms_refresh.")
public record AuthResponse(
        @Schema(description = "JWT para el header Authorization: Bearer ...") String accessToken,
        @Schema(example = "Bearer") String tokenType,
        @Schema(description = "Segundos de vigencia del access token", example = "900") long expiresIn,
        UsuarioResponse usuario) {
}
