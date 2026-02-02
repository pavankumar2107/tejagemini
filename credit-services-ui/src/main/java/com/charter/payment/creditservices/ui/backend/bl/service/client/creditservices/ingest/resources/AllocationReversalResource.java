package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * AllocationReversalResource
 */
@Data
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

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
