package cl.duoc.api_milsabores.common.error;

import jakarta.validation.ConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.databind.exc.MismatchedInputException;

/** Respuesta de error uniforme: { status, mensaje, errores, timestamp }. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ApiError> manejarApi(ApiException ex) {
        return responder(ex.getStatus(), ex.getMessage(), ex.getErrores());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> manejarValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errores.putIfAbsent(e.getField(), e.getDefaultMessage()));
        ex.getBindingResult().getGlobalErrors()
                .forEach(e -> errores.putIfAbsent(e.getObjectName(), e.getDefaultMessage()));
        return responder(HttpStatus.BAD_REQUEST, "Hay datos inválidos en la solicitud.", errores);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<ApiError> manejarRestricciones(ConstraintViolationException ex) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(v -> errores.putIfAbsent(
                v.getPropertyPath().toString(), v.getMessage()));
        return responder(HttpStatus.BAD_REQUEST, "Hay datos inválidos en la solicitud.", errores);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> manejarJsonInvalido(HttpMessageNotReadableException ex) {
        if (ex.getCause() instanceof MismatchedInputException causa && !causa.getPath().isEmpty()) {
            String campo = causa.getPath().get(causa.getPath().size() - 1).getPropertyName();
            if (campo != null) {
                return responder(HttpStatus.BAD_REQUEST, "Hay datos inválidos en la solicitud.",
                        Map.of(campo, mensajeDeTipo(campo, causa.getTargetType())));
            }
        }
        return responder(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es un JSON válido.", Map.of());
    }

    private static String mensajeDeTipo(String campo, Class<?> tipo) {
        if (tipo != null && (Number.class.isAssignableFrom(tipo) || tipo.isPrimitive())) {
            return switch (campo) {
                case "precio" -> "El precio debe ser un número entero.";
                case "stock" -> "El stock debe ser un número entero.";
                case "stockCritico" -> "El stock crítico debe ser un número entero.";
                default -> "El campo '" + campo + "' debe ser un número válido.";
            };
        }
        return "El campo '" + campo + "' tiene un valor inválido.";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiError> manejarIntegridad(DataIntegrityViolationException ex) {
        log.warn("Violación de integridad de datos: {}", ex.getMostSpecificCause().getMessage());
        return responder(HttpStatus.CONFLICT,
                "La operación entra en conflicto con datos existentes.", Map.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ApiError> manejarTipo(MethodArgumentTypeMismatchException ex) {
        return responder(HttpStatus.BAD_REQUEST,
                "El parámetro '" + ex.getName() + "' tiene un valor inválido.", Map.of());
    }

    @ExceptionHandler({AccessDeniedException.class, AuthorizationDeniedException.class})
    ResponseEntity<ApiError> manejarAccesoDenegado(RuntimeException ex) {
        return responder(HttpStatus.FORBIDDEN, "No tienes permisos para realizar esta acción.", Map.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ApiError> manejarRutaInexistente(NoResourceFoundException ex) {
        return responder(HttpStatus.NOT_FOUND, "La ruta solicitada no existe.", Map.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<ApiError> manejarMetodo(HttpRequestMethodNotSupportedException ex) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED, "Método HTTP no permitido en esta ruta.", Map.of());
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> manejarInesperado(Exception ex) {
        log.error("Error inesperado", ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado.", Map.of());
    }

    private ResponseEntity<ApiError> responder(HttpStatus status, String mensaje, Map<String, String> errores) {
        return ResponseEntity.status(status).body(ApiError.of(status.value(), mensaje, errores));
    }
}
