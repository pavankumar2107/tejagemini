package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * ReturnFeeReversalResource
 */
@Data
public class ReturnFeeReversalResource {
    @JsonProperty("reversalId")
    private String reversalId;

    @JsonProperty("needsApproval")
    private boolean needsApproval;

    @JsonProperty("submittedBy")
    private UserResource submittedBy;

    @JsonProperty("approvedBy")
    private UserResource approvedBy;

    @JsonProperty("timestamp")
    private Instant timestamp;

    @JsonProperty("status")
    private ReversalStatusResource status;

    @JsonProperty("notes")
    private String notes;

    @JsonProperty("amount")
    private BigDecimal amount;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
