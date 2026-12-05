package cl.duoc.api_milsabores.service;

import cl.duoc.api_milsabores.common.error.ApiException;
import cl.duoc.api_milsabores.config.AppProperties;
import cl.duoc.api_milsabores.dto.AuthResponse;
import cl.duoc.api_milsabores.dto.LoginRequest;
import cl.duoc.api_milsabores.dto.UsuarioResponse;
import cl.duoc.api_milsabores.model.RefreshToken;
import cl.duoc.api_milsabores.model.Usuario;
import cl.duoc.api_milsabores.repository.RefreshTokenRepository;
import cl.duoc.api_milsabores.repository.UsuarioRepository;
import java.time.Instant;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Login, refresh con rotación y logout. Reusar un token revocado cierra todas las sesiones. */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    /** Respuesta JSON + refresh token para la cookie. */
    public record Sesion(AuthResponse respuesta, String refreshToken) {
    }

    private final UsuarioRepository usuarios;
    private final RefreshTokenRepository refreshTokens;
    private final TokenService tokens;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties props;

    public AuthService(UsuarioRepository usuarios, RefreshTokenRepository refreshTokens, TokenService tokens,
            PasswordEncoder passwordEncoder, AppProperties props) {
        this.usuarios = usuarios;
        this.refreshTokens = refreshTokens;
        this.tokens = tokens;
        this.passwordEncoder = passwordEncoder;
        this.props = props;
    }

    @Transactional
    public Sesion login(LoginRequest request) {
        String correo = request.correo().trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuarios.findByCorreo(correo)
                .filter(u -> passwordEncoder.matches(request.contrasena(), u.getPasswordHash()))
                .orElseThrow(() -> ApiException.noAutenticado("Correo o contraseña incorrectos."));
        return emitirSesion(usuario);
    }

    @Transactional(noRollbackFor = ApiException.class)
    public Sesion refrescar(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw ApiException.noAutenticado("No hay una sesión activa.");
        }
        RefreshToken guardado = refreshTokens.findByTokenHash(TokenService.hash(refreshToken))
                .orElseThrow(() -> ApiException.noAutenticado("La sesión no es válida."));

        if (guardado.isRevocado()) {
            int revocados = refreshTokens.revocarTodosDelUsuario(guardado.getUsuario().getId());
            log.warn("Refresh token reutilizado para el usuario {}: se revocaron {} sesiones.",
                    guardado.getUsuario().getId(), revocados);
            throw ApiException.noAutenticado("La sesión fue cerrada por seguridad. Inicia sesión nuevamente.");
        }
        if (guardado.estaVencido()) {
            guardado.revocar();
            throw ApiException.noAutenticado("La sesión expiró. Inicia sesión nuevamente.");
        }

        guardado.revocar();
        return emitirSesion(guardado.getUsuario());
    }

    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        refreshTokens.findByTokenHash(TokenService.hash(refreshToken)).ifPresent(RefreshToken::revocar);
    }

    private Sesion emitirSesion(Usuario usuario) {
        String refresh = tokens.generarRefreshToken();
        refreshTokens.save(new RefreshToken(TokenService.hash(refresh), usuario,
                Instant.now().plus(props.jwt().refreshTtl())));
        AuthResponse respuesta = new AuthResponse(tokens.generarAccessToken(usuario), "Bearer",
                tokens.accessTtlSegundos(), UsuarioResponse.from(usuario));
        return new Sesion(respuesta, refresh);
    }
}
