package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.RefundReversalReason;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ReversalStatus;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class ReturnFeeReversalModel {
    private String reversalId;
    private boolean needsApproval;
    private BasicUserModel submittedBy;
    private BasicUserModel approvedBy;
    private Instant timestamp;
    private RefundReversalReason reason;
    private String notes;
    private BigDecimal amount;
    private ReversalStatus status;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
