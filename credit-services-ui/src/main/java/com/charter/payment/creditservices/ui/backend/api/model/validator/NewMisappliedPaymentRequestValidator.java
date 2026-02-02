package com.charter.payment.creditservices.ui.backend.api.model.validator;

import com.charter.payment.creditservices.ui.backend.api.model.NewMisappliedPaymentRequestModel;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.hibernate.validator.internal.engine.constraintvalidation.ConstraintValidatorContextImpl;
import org.springframework.beans.factory.annotation.Value;

public class NewMisappliedPaymentRequestValidator implements ConstraintValidator<NewMisappliedPaymentRequestConstraint, String> {
    @Value("${credit-services-backend.misapplied-payment-max-comment-length}")
    public int maxCommentSize;

    @Override
    public void initialize(NewMisappliedPaymentRequestConstraint newMisappliedPaymentRequestModel){}

    @Override
    public boolean isValid(String comment, ConstraintValidatorContext constraintValidatorContext) {
        return comment == null || comment.length() <= maxCommentSize;
    }
}
