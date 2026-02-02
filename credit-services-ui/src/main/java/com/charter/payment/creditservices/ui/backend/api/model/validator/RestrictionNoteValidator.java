package com.charter.payment.creditservices.ui.backend.api.model.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Value;

public class RestrictionNoteValidator implements ConstraintValidator<RestrictionNoteConstraint, String> {
    @Value("${credit-services-backend.restrictions-max-note-length}")
    public int maxNoteSize;

    @Override
    public void initialize(RestrictionNoteConstraint restrictionRequestModel){}

    @Override
    public boolean isValid(String note, ConstraintValidatorContext constraintValidatorContext) {
        return note != null && !note.isEmpty() && note.length() <= maxNoteSize;
    }
}
