package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Instant;

@EqualsAndHashCode(callSuper = true)
@Data
public class MisappliedPaymentRequestResource extends PaymentExceptionResource {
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
}
