package de.hsos.swa.filesave.shared.validation.constraints;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import de.hsos.swa.filesave.shared.validation.validator.TagInputValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * @author Chantal Westenberg
 */
@Constraint(validatedBy = {TagInputValidator.class})
@Target({ElementType.TYPE, ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ValidTagInputConstraint {
    String message() default "Tag input is invalid";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
