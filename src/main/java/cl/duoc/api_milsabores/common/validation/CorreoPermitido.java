package cl.duoc.api_milsabores.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.List;
import java.util.Locale;

/** Correo de un dominio permitido. */
@Documented
@Constraint(validatedBy = CorreoPermitido.Validador.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface CorreoPermitido {

    List<String> DOMINIOS = List.of("@duoc.cl", "@profesor.duoc.cl", "@gmail.com");

    String message() default "Solo se permiten correos @duoc.cl, @profesor.duoc.cl o @gmail.com.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validador implements ConstraintValidator<CorreoPermitido, String> {
        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (value == null || value.isBlank()) {
                return true;
            }
            String correo = value.trim().toLowerCase(Locale.ROOT);
            return correo.matches("^[^@\\s]+@[^@\\s]+$") && DOMINIOS.stream().anyMatch(correo::endsWith);
        }
    }
}
