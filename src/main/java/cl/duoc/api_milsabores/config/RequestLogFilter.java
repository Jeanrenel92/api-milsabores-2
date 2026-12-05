package cl.duoc.api_milsabores.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Registra cada petición a /api: al entrar (método y ruta) y al salir (status y duración).
 * Corre antes que Spring Security, así que también registra los 401 y 403.
 * Para silenciarlo: logging.level.cl.duoc.api_milsabores.config.RequestLogFilter=OFF
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLogFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLogFilter.class);

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Swagger, actuator y la consola H2 generarían ruido.
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String query = request.getQueryString();
        String peticion = request.getMethod() + " " + request.getRequestURI() + (query == null ? "" : "?" + query);
        // Una línea al entrar y otra al salir: el SQL de la petición queda entre ambas.
        log.info("→ {}", peticion);
        long inicio = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            long ms = (System.nanoTime() - inicio) / 1_000_000;
            log.info("← {} {} ({} ms)", response.getStatus(), peticion, ms);
        }
    }
}
