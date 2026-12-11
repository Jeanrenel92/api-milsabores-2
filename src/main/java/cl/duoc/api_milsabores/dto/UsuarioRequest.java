package cl.duoc.api_milsabores.dto;

import cl.duoc.api_milsabores.common.validation.CorreoPermitido;
import cl.duoc.api_milsabores.common.validation.Reglas;
import cl.duoc.api_milsabores.common.validation.RunValido;
import cl.duoc.api_milsabores.model.Rol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Schema(description = "Datos de un usuario creado o editado por un administrador")
public record UsuarioRequest(
        @Schema(example = "19.011.022-2") @NotBlank(message = "El RUN es obligatorio.") @RunValido String run,
        @Schema(example = "Ana") @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres.") String nombre,
        @Schema(example = "Pérez Soto") @NotBlank(message = "Los apellidos son obligatorios.")
        @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres.") String apellidos,
        @Schema(example = "ana@gmail.com") @NotBlank(message = "El correo es obligatorio.")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres.") @CorreoPermitido String correo,
        @Schema(example = "clave1", description = "Obligatoria al crear. Al editar, vacía o ausente conserva la actual.")
        @Pattern(regexp = Reglas.CONTRASENA_REGEX, message = Reglas.CONTRASENA_MENSAJE) String contrasena,
        @Schema(example = "2000-05-10") @NotNull(message = "La fecha de nacimiento es obligatoria.")
        @PastOrPresent(message = "La fecha de nacimiento no puede ser futura.") LocalDate fechaNacimiento,
        @Schema(example = "Región Metropolitana de Santiago") @NotBlank(message = "Debes seleccionar una región.") String region,
        @Schema(example = "Santiago") @NotBlank(message = "Debes seleccionar una comuna.") String comuna,
        @Schema(example = "Av. Siempre Viva 123") @NotBlank(message = "La dirección es obligatoria.")
        @Size(max = 300, message = "La dirección no puede superar los 300 caracteres.") String direccion,
        @Schema(example = "VENDEDOR", description = "ADMIN, VENDEDOR o CLIENTE") @NotNull(message = "El rol es obligatorio.") Rol rol) {
}
