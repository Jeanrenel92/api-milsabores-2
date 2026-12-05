package cl.duoc.api_milsabores.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentación Swagger: http://localhost:8080/swagger-ui.html */
@Configuration
public class OpenApiConfig {

    public static final String BEARER = "bearerAuth";

    @Bean
    OpenAPI milSaboresOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Mil Sabores")
                        .version("1.0.0")
                        .description("""
                                API REST de la pastelería Mil Sabores: catálogo, usuarios, pedidos y autenticación JWT.

                                Para probar rutas protegidas: ejecuta **POST /api/auth/login**, copia el `accessToken` \
                                y pégalo en el botón **Authorize**.
                                """))
                .components(new Components().addSecuritySchemes(BEARER, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Access token obtenido en /api/auth/login o /api/auth/refresh")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER));
    }
}
