package cl.smartvolt.smartvolt_api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** RUT chileno con dígito verificador correcto (módulo 11). Acepta puntos y guion. */
@Documented
@Constraint(validatedBy = RutValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface RutValido {

    String message() default "El RUT no es válido (revisa el dígito verificador).";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}