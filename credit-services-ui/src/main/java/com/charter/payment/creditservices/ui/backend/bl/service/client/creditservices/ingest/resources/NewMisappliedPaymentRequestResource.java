package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

import java.util.Set;

@Data
public class NewMisappliedPaymentRequestResource {
    private String originalDepositId;
    private Set<PaymentAllocationResource> paymentAllocations;
    private UserResource createdBy;
    private boolean needsApproval;
    private MisappliedPaymentReasonResource reason;
    private String tmsTicketNumber;
    private String comment;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
