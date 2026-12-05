package cl.duoc.api_milsabores.common.validation;

/** Expresiones y mensajes compartidos por los DTOs. */
public final class Reglas {

    private Reglas() {
    }

    /** Vacía o 4-10 caracteres sin espacios en los extremos. */
    public static final String CONTRASENA_REGEX = "^$|^\\S(.{2,8})\\S$";

    public static final String CONTRASENA_MENSAJE =
            "La contraseña debe tener entre 4 y 10 caracteres, sin espacios al inicio o al final.";

    public static final String CODIGO_PRODUCTO_REGEX = "^[A-Za-z0-9-]{2,20}$";

    public static final String URL_REGEX = "^https?://\\S+$";
}
