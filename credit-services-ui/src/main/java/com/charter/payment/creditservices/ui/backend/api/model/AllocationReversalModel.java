package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.ReversalStatus;
import com.charter.payment.creditservices.ui.backend.api.model.mapper.ReversalAllocationModel;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

/**
 * AllocationReversalModel
 */
@Data
public class AllocationReversalModel {
    @JsonProperty("reversalId")
    private String reversalId;

    @JsonProperty("amount")
    private BigDecimal amount;

    @JsonProperty("status")
    private ReversalStatus status;

    @JsonProperty("submittedBy")
    private BasicUserModel submittedBy;

    @JsonProperty("approvedBy")
    private BasicUserModel approvedBy;

    @JsonProperty("reason")
    private String reason;

    @JsonProperty("notes")
    private String notes;

    @JsonProperty("timestamp")
    private Instant timestamp;

    private AllocationModel adjustmentAllocation;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
