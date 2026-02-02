package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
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