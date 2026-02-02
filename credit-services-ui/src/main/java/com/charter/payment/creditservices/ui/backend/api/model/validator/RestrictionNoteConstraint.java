package com.charter.payment.creditservices.ui.backend.api.model.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = RestrictionNoteValidator.class)
@Target( { ElementType.METHOD, ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface RestrictionNoteConstraint {
    String message() default "Notes cannot be blank, and must not exceed the specified maximum length";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
