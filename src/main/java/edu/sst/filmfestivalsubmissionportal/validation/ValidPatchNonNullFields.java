package edu.sst.filmfestivalsubmissionportal.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates that a PATCH request does not supply explicit {@code null} values for required fields.
 */
@Documented
@Constraint(validatedBy = PatchNonNullFieldsValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPatchNonNullFields {

    String message() default "Explicit null is not allowed for required fields";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
