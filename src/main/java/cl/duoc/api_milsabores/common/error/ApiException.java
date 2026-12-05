package cl.duoc.api_milsabores.common.error;

import java.util.Map;
import org.springframework.http.HttpStatus;

/** Error de negocio con status HTTP y errores por campo. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final Map<String, String> errores;

    public ApiException(HttpStatus status, String mensaje) {
        this(status, mensaje, Map.of());
    }

    public ApiException(HttpStatus status, String mensaje, Map<String, String> errores) {
        super(mensaje);
        this.status = status;
        this.errores = errores;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public Map<String, String> getErrores() {
        return errores;
    }

    public static ApiException noEncontrado(String mensaje) {
        return new ApiException(HttpStatus.NOT_FOUND, mensaje);
    }

    public static ApiException conflicto(String mensaje) {
        return new ApiException(HttpStatus.CONFLICT, mensaje);
    }

    public static ApiException conflicto(String campo, String mensaje) {
        return new ApiException(HttpStatus.CONFLICT, mensaje, Map.of(campo, mensaje));
    }

    public static ApiException solicitudInvalida(String mensaje) {
        return new ApiException(HttpStatus.BAD_REQUEST, mensaje);
    }

    public static ApiException campoInvalido(String campo, String mensaje) {
        return new ApiException(HttpStatus.BAD_REQUEST, "Hay datos inválidos en la solicitud.",
                Map.of(campo, mensaje));
    }

    public static ApiException noAutenticado(String mensaje) {
        return new ApiException(HttpStatus.UNAUTHORIZED, mensaje);
    }
}
