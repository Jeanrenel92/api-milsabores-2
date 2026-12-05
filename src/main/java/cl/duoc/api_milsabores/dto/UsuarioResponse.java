package cl.duoc.api_milsabores.dto;

import cl.duoc.api_milsabores.model.Rol;
import cl.duoc.api_milsabores.model.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "Usuario sin datos sensibles (nunca incluye la contraseña)")
public record UsuarioResponse(
        Long id,
        String run,
        String nombre,
        String apellidos,
        String correo,
        LocalDate fechaNacimiento,
        String region,
        String comuna,
        String direccion,
        Rol rol,
        Instant creadoEn) {

    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo(),
                u.getFechaNacimiento(), u.getRegion(), u.getComuna(), u.getDireccion(), u.getRol(),
                u.getCreadoEn());
    }
}
