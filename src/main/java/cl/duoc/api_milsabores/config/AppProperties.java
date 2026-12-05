package cl.duoc.api_milsabores.config;

import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Propiedades con prefijo "app". */
@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Cors cors, Admin admin) {

    public record Jwt(String secret, String issuer, Duration accessTtl, Duration refreshTtl, boolean cookieSecure) {
    }

    public record Cors(List<String> allowedOrigins) {
    }

    public record Admin(String correo, String password) {
    }
}
