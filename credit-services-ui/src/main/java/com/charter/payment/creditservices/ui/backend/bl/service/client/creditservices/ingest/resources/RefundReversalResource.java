package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;
import java.util.Set;

/**
 * RefundReversalResource
 */
@Data
public class RefundReversalResource {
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

    @JsonProperty("reason")
    private RefundReversalReasonResource reason;

    @JsonProperty("paymentAllocations")
    private Set<ReversalAllocationResource> paymentAllocations;

    @JsonProperty("notes")
    private String notes;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
