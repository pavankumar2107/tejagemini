package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.RefundReversalReason;
import com.charter.payment.creditservices.ui.backend.api.model.mapper.ReversalAllocationModel;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

import static org.springframework.util.ObjectUtils.isEmpty;

@Data
public class RefundReversalModel {
    private String reversalId;
    private boolean needsApproval;
    private BasicUserModel submittedBy;
    private BasicUserModel approvedBy;
    private Instant timestamp;
    private RefundReversalReason reason;
    private Set<ReversalAllocationModel> paymentAllocations;
    private String notes;

    public final BigDecimal sumAllocations() {
        return isEmpty(paymentAllocations) ? BigDecimal.ZERO :
                paymentAllocations.stream().map(ReversalAllocationModel::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
