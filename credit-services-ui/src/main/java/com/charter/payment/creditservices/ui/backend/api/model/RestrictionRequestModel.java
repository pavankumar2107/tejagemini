package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.validator.RestrictionNoteConstraint;
import jakarta.validation.constraints.NotBlank;

import com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources.UserResource;
import lombok.Data;

@Data
public class RestrictionRequestModel {
    private RestrictionModel paymentRestriction;
    @RestrictionNoteConstraint
    private String note;
    private UserResource user;
}
