package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * AllocationReversalResource
 */
@Data
@ToString
public class AllocationReversalResource {
    @JsonProperty("reversalId")
    private String reversalId;

    @JsonProperty("amount")
    private BigDecimal amount;

    @JsonProperty("status")
    private ReversalStatusResource status;

    @JsonProperty("submittedBy")
    private UserResource submittedBy;

    @JsonProperty("approvedBy")
    private UserResource approvedBy;

    @JsonProperty("reason")
    private String reason;

    @JsonProperty("notes")
    private String notes;

    @JsonProperty("createdAt")
    private Instant createdAt;
}
