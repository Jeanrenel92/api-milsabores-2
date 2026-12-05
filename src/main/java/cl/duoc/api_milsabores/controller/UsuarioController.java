package cl.duoc.api_milsabores.controller;

import cl.duoc.api_milsabores.dto.PerfilRequest;
import cl.duoc.api_milsabores.dto.UsuarioRequest;
import cl.duoc.api_milsabores.dto.UsuarioResponse;
import cl.duoc.api_milsabores.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Administración de cuentas (ADMIN) y perfil propio")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar usuarios", description = "Filtra por RUN, nombre, apellidos o correo. Solo ADMIN.")
    public List<UsuarioResponse> listar(@Parameter(description = "Texto a buscar") @RequestParam(required = false) String q) {
        return service.listar(q);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtener un usuario", description = "Solo ADMIN.")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear usuario", description = "Crea un cliente o un administrador. Solo ADMIN.")
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest request) {
        UsuarioResponse creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/usuarios/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Editar usuario", description = "Contraseña vacía conserva la actual. "
            + "Un admin no puede quitarse su propio rol. Solo ADMIN.")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return service.actualizar(id, request, Long.valueOf(jwt.getSubject()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar usuario", description = "No permite eliminar la propia cuenta, "
            + "al último admin ni a usuarios con pedidos. Solo ADMIN.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        service.eliminar(id, Long.valueOf(jwt.getSubject()));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    @Operation(summary = "Ver mi perfil", description = "Cualquier usuario con sesión.")
    public UsuarioResponse miPerfil(@AuthenticationPrincipal Jwt jwt) {
        return service.obtener(Long.valueOf(jwt.getSubject()));
    }

    @PutMapping("/me")
    @Operation(summary = "Editar mi perfil", description = "No cambia RUN, correo ni rol.")
    public UsuarioResponse editarMiPerfil(@Valid @RequestBody PerfilRequest request, @AuthenticationPrincipal Jwt jwt) {
        return service.actualizarPerfil(Long.valueOf(jwt.getSubject()), request);
    }
}
