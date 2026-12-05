package cl.duoc.api_milsabores.controller;

import cl.duoc.api_milsabores.config.AppProperties;
import cl.duoc.api_milsabores.dto.AuthResponse;
import cl.duoc.api_milsabores.dto.LoginRequest;
import cl.duoc.api_milsabores.dto.RegistroRequest;
import cl.duoc.api_milsabores.dto.UsuarioResponse;
import cl.duoc.api_milsabores.service.AuthService;
import cl.duoc.api_milsabores.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.Duration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro, login, renovación del token y cierre de sesión")
public class AuthController {

    public static final String COOKIE_REFRESH = "ms_refresh";
    private static final String COOKIE_PATH = "/api/auth";

    private final AuthService authService;
    private final UsuarioService usuarioService;
    private final AppProperties props;

    public AuthController(AuthService authService, UsuarioService usuarioService, AppProperties props) {
        this.authService = authService;
        this.usuarioService = usuarioService;
        this.props = props;
    }

    @PostMapping("/register")
    @SecurityRequirements
    @Operation(summary = "Registrar cliente", description = "Crea una cuenta con rol CLIENTE. Valida RUN, dominio "
            + "del correo, contraseña de 4 a 10 caracteres y que la comuna pertenezca a la región.")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        UsuarioResponse creado = usuarioService.registrar(request);
        return ResponseEntity.created(URI.create("/api/usuarios/" + creado.id())).body(creado);
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Iniciar sesión", description = "Devuelve el access token (15 min) y deja el refresh "
            + "token (7 días) en la cookie HttpOnly ms_refresh.")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return conCookie(authService.login(request));
    }

    @PostMapping("/refresh")
    @SecurityRequirements
    @Operation(summary = "Renovar el access token", description = "Usa la cookie ms_refresh, la revoca y entrega "
            + "una nueva (rotación). El frontend lo llama al recargar la página para recuperar la sesión.")
    public ResponseEntity<AuthResponse> refrescar(
            @Parameter(hidden = true) @CookieValue(name = COOKIE_REFRESH, required = false) String refreshToken) {
        return conCookie(authService.refrescar(refreshToken));
    }

    @PostMapping("/logout")
    @SecurityRequirements
    @Operation(summary = "Cerrar sesión", description = "Revoca el refresh token y borra la cookie.")
    public ResponseEntity<Void> logout(
            @Parameter(hidden = true) @CookieValue(name = COOKIE_REFRESH, required = false) String refreshToken) {
        authService.logout(refreshToken);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString())
                .build();
    }

    private ResponseEntity<AuthResponse> conCookie(AuthService.Sesion sesion) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(sesion.refreshToken(), props.jwt().refreshTtl()).toString())
                .body(sesion.respuesta());
    }

    /** Cookie HttpOnly y SameSite=Strict. */
    private ResponseCookie cookie(String valor, Duration maxAge) {
        return ResponseCookie.from(COOKIE_REFRESH, valor)
                .httpOnly(true)
                .secure(props.jwt().cookieSecure())
                .sameSite("Strict")
                .path(COOKIE_PATH)
                .maxAge(maxAge)
                .build();
    }
}
