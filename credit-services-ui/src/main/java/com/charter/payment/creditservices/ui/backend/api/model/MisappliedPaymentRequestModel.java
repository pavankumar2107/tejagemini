package com.charter.payment.creditservices.ui.backend.api.model;

import java.time.Instant;

import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentExceptionsStatus;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class MisappliedPaymentRequestModel extends PaymentExceptionModel {
    private Instant createdAt;
    private BasicUserModel createdBy;
    private BasicUserModel approvedBy;
    private Instant approvedAt;
    private String notes = null;
    private PaymentExceptionsStatus status;
    private String tmsTicketNumber;
}
