package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.Instant;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString
public class MisappliedPaymentRequestResource extends PaymentExceptionResource {

    @JsonProperty("exceptionId")
    private String exceptionId;

    @JsonProperty("reason")
    private MisappliedPaymentReasonResource reason;

    @JsonProperty("createdAt")
    private Instant createdAt;

    @JsonProperty("createdBy")
    private UserResource createdBy;

    @JsonProperty("approvedBy")
    private UserResource approvedBy;

    @JsonProperty("approvedAt")
    private Instant approvedAt;

    @JsonProperty("notes")
    private String notes = null;

    @JsonProperty("originalDepositTransactionId")
    private String originalDepositTransactionId = null;

    @JsonProperty("tmsTicketNumber")
    private String tmsTicketNumber;
}